package com.techvehicle.app.data.catalog

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import com.techvehicle.app.data.firebase.FirebaseAiConfig
import com.techvehicle.app.data.firebase.classifyFirebaseAiError
import com.techvehicle.app.data.model.DtcRecord
import com.techvehicle.app.data.model.TranslatedDtcBundle
import com.techvehicle.app.ui.theme.SupportedLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

sealed class DtcTranslationResult {
    data class Success(val bundle: TranslatedDtcBundle) : DtcTranslationResult()
    data class Error(
        val message: String,
        val fallbackBundle: TranslatedDtcBundle?
    ) : DtcTranslationResult()
}

class DtcTranslationRepository(
    context: Context? = null
) {
    private val appContext = context?.applicationContext
    private val memoryCache = ConcurrentHashMap<String, TranslatedDtcBundle>()
    private val jsonCodec = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "translatedDescription" to Schema.string(
                description = "Accurate, natural workshop translation of the DTC fault description"
            ),
            "possibleCauses" to Schema.array(
                items = Schema.string(),
                description = "Translated list of possible mechanical or electrical root causes"
            ),
            "symptoms" to Schema.array(
                items = Schema.string(),
                description = "Translated list of visible vehicle/machine symptoms"
            ),
            "diagnosticProcedure" to Schema.array(
                items = Schema.string(),
                description = "Step-by-step multimeter, scan tool, or hydraulic test procedures preserving tools and exact numbers"
            ),
            "repairSolutions" to Schema.array(
                items = Schema.string(),
                description = "Practical technician repair steps and OEM part replacement actions"
            ),
            "safetyPrecautions" to Schema.array(
                items = Schema.string(),
                description = "Safety warnings for technicians preserving temperatures, voltages, and pressure ratings"
            )
        )
    )

    private val translationModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FirebaseAiConfig.Models.TRANSLATION,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = translationSchema
                temperature = 0.2f
            }
        )
    }

    private val fastTranslationModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FirebaseAiConfig.Models.FAST_LOOKUP,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = translationSchema
                temperature = 0.2f
            }
        )
    }

    fun getCachedTranslation(dtcCode: String, languageCode: String): TranslatedDtcBundle? {
        val cacheKey = cacheKey(dtcCode, languageCode)
        memoryCache[cacheKey]?.let { return it }
        val prefs = appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) ?: return null
        val raw = prefs.getString(cacheKey, null) ?: return null
        return runCatching {
            jsonCodec.decodeFromString<TranslatedDtcBundle>(raw)
        }.onSuccess {
            memoryCache[cacheKey] = it
        }.getOrNull()
    }

    private fun saveToCache(bundle: TranslatedDtcBundle) {
        val key = cacheKey(bundle.dtcCode, bundle.languageCode)
        memoryCache[key] = bundle
        val prefs = appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) ?: return
        runCatching {
            prefs.edit().putString(key, jsonCodec.encodeToString(bundle)).apply()
        }
    }

    suspend fun translateDtcRecord(
        record: DtcRecord,
        language: SupportedLanguage,
        forceAiRefresh: Boolean = false
    ): DtcTranslationResult {
        if (language == SupportedLanguage.ENGLISH) {
            return DtcTranslationResult.Success(englishBundle(record))
        }

        if (!forceAiRefresh) {
            getCachedTranslation(record.code, language.code)?.let { cached ->
                return DtcTranslationResult.Success(cached)
            }
            curatedTranslation(record, language)?.let { curated ->
                saveToCache(curated)
                return DtcTranslationResult.Success(curated)
            }
        }

        val diagnosticStepsList = record.diagnosticChecks.map { chk ->
            "Step ${chk.step} (${chk.title}): ${chk.procedure} [Tool: ${chk.toolRequired} | Target: ${chk.expectedReading}]"
        }

        val prompt = buildTranslationPrompt(record, language, diagnosticStepsList)

        return try {
            val response = withTimeout(FirebaseAiConfig.Timeouts.AI_REQUEST_TIMEOUT_MS) {
                try {
                    withTimeout(FirebaseAiConfig.Timeouts.STREAM_FIRST_CHUNK_TIMEOUT_MS) {
                        translationModel.generateContent(prompt)
                    }
                } catch (_: TimeoutCancellationException) {
                    Log.w(
                        TAG,
                        "Primary DTC translation timed out for ${record.code}; retrying with ${FirebaseAiConfig.Models.FAST_LOOKUP}."
                    )
                    withTimeout(FirebaseAiConfig.Timeouts.FALLBACK_UNARY_TIMEOUT_MS) {
                        fastTranslationModel.generateContent(prompt)
                    }
                }
            }
            val rawJson = response.text
                ?: throw IllegalStateException("Translation model returned an empty response.")

            val parsed = JSONObject(rawJson)
            val bundle = TranslatedDtcBundle(
                dtcCode = record.code,
                languageCode = language.code,
                originalEnglishDescription = record.faultDescription,
                translatedDescription = parsed.optString("translatedDescription", record.faultDescription)
                    .ifBlank { record.faultDescription },
                possibleCauses = jsonArrayToList(parsed.optJSONArray("possibleCauses"))
                    .ifEmpty { record.possibleCauses },
                symptoms = jsonArrayToList(parsed.optJSONArray("symptoms"))
                    .ifEmpty { record.symptoms },
                diagnosticProcedure = jsonArrayToList(parsed.optJSONArray("diagnosticProcedure"))
                    .ifEmpty { diagnosticStepsList },
                repairSolutions = jsonArrayToList(parsed.optJSONArray("repairSolutions"))
                    .ifEmpty { record.correctiveActions },
                safetyPrecautions = jsonArrayToList(parsed.optJSONArray("safetyPrecautions"))
                    .ifEmpty { record.safetyWarnings },
                sourceLabel = "Firebase AI • ${language.nativeName}",
                isAiGenerated = true
            )
            saveToCache(bundle)
            DtcTranslationResult.Success(bundle)
        } catch (timeout: TimeoutCancellationException) {
            Log.w(TAG, "DTC translation timed out for ${record.code} -> ${language.code} (falling back to offline bundle)")
            DtcTranslationResult.Error(
                message = "Translation request timed out. Showing offline workshop reference.",
                fallbackBundle = curatedTranslation(record, language) ?: offlineLanguageHintBundle(record, language)
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            val diagnostics = classifyFirebaseAiError(e, FirebaseAiConfig.Models.TRANSLATION)
            if (diagnostics.isAppCheckError) {
                Log.e(
                    TAG,
                    "DTC translation App Check failure for ${record.code} -> ${language.code}: ${diagnostics.logSummary}\n${diagnostics.troubleshootingHint}"
                )
            } else {
                Log.w(
                    TAG,
                    "DTC translation unavailable for ${record.code} -> ${language.code}: ${diagnostics.logSummary}"
                )
            }
            DtcTranslationResult.Error(
                message = diagnostics.userMessage,
                fallbackBundle = curatedTranslation(record, language) ?: offlineLanguageHintBundle(record, language)
            )
        }
    }

    private fun buildTranslationPrompt(
        record: DtcRecord,
        language: SupportedLanguage,
        diagnosticStepsList: List<String>
    ): String {
        val hindiStyleGuidance = if (language == SupportedLanguage.HINDI) {
            """
            HINDI TRANSLATION QUALITY RULES (CRITICAL):
            - Write modern, simple, clear, grammatically accurate automotive Hindi used by trained workshop mechanics.
            - NEVER do word-for-word literal translations or use heavy Sanskritized words.
            - Keep standard technical abbreviations & nouns unchanged: ECU, ECM, DTC, EGR, DPF, SCR, ABS, CAN Bus, Sensor, Actuator, OBD-II, RPM, Bar, Volt, Ohm.
            - Style examples:
              * Exhaust Gas Recirculation Flow Malfunction -> एग्जॉस्ट गैस रीसर्कुलेशन सिस्टम में गैस के प्रवाह से जुड़ी खराबी।
              * Engine Coolant Temperature Sensor -> इंजन के कूलेंट का तापमान मापने वाला सेंसर।
              * Fuel Pressure Too Low -> फ्यूल सिस्टम में ईंधन का दबाव सामान्य से कम है।
              * Open Circuit -> इलेक्ट्रिकल सर्किट में कनेक्शन टूट गया है या संपर्क नहीं बन रहा है।
              * Short Circuit -> इलेक्ट्रिकल वायरिंग में शॉर्ट सर्किट की समस्या है।
            """.trimIndent()
        } else {
            """
            TRANSLATION STYLE RULES:
            - Translate into natural, clear, accurate ${language.englishName} (${language.nativeName}) used by automotive and heavy machinery service technicians.
            - Preserve technical tokens like ECU, ECM, DTC, EGR, DPF, SCR, ABS, CAN Bus, OBD-II, Sensor, Actuator, part numbers, voltages, pressures, and temperatures accurately.
            """.trimIndent()
        }

        return """
            You are a senior multilingual automotive & heavy equipment diagnostic technical translator.
            Translate ALL 6 fields of Diagnostic Trouble Code ${record.code} (${record.manufacturer}) from English into ${language.englishName} (${language.nativeName}).

            $hindiStyleGuidance

            SOURCE RECORD:
            DTC Code: ${record.code}
            Fault Description: ${record.faultDescription}
            Possible Causes: ${record.possibleCauses.joinToString(" || ")}
            Symptoms: ${record.symptoms.joinToString(" || ")}
            Diagnostic Procedure Steps: ${diagnosticStepsList.joinToString(" || ")}
            Repair Solutions: ${record.correctiveActions.joinToString(" || ")}
            Safety Precautions: ${record.safetyWarnings.joinToString(" || ")}
        """.trimIndent()
    }

    private fun jsonArrayToList(array: org.json.JSONArray?): List<String> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optString(i).trim()
                if (item.isNotEmpty()) add(item)
            }
        }
    }

    private fun englishBundle(record: DtcRecord): TranslatedDtcBundle {
        return TranslatedDtcBundle(
            dtcCode = record.code,
            languageCode = SupportedLanguage.ENGLISH.code,
            originalEnglishDescription = record.faultDescription,
            translatedDescription = record.faultDescription,
            possibleCauses = record.possibleCauses,
            symptoms = record.symptoms,
            diagnosticProcedure = record.diagnosticChecks.map { chk ->
                "Step ${chk.step} — ${chk.title}: ${chk.procedure} (${chk.toolRequired} | Target: ${chk.expectedReading})"
            },
            repairSolutions = record.correctiveActions,
            safetyPrecautions = record.safetyWarnings,
            sourceLabel = "OEM English Specification",
            isAiGenerated = false
        )
    }

    private fun offlineLanguageHintBundle(
        record: DtcRecord,
        language: SupportedLanguage
    ): TranslatedDtcBundle? {
        if (language == SupportedLanguage.HINDI) {
            return DtcHindiExplainer.buildFullHindiBundle(record).copy(
                sourceLabel = "TVA ऑफ़लाइन संदर्भ"
            )
        }
        return null
    }

    fun curatedTranslation(
        record: DtcRecord,
        language: SupportedLanguage
    ): TranslatedDtcBundle? {
        val key = "${record.code.uppercase()}_${language.code.uppercase()}"
        CuratedDtcTranslations.bundles[key]?.let { return it }
        if (language == SupportedLanguage.HINDI) {
            val baseBundle = DtcHindiExplainer.buildFullHindiBundle(record)
            return if (record.id.startsWith("JCB-SV-") || record.id.startsWith("DTCD-")) {
                baseBundle.copy(sourceLabel = "TVA प्रमाणित JCB Stage V हिंदी मैनुअल")
            } else {
                baseBundle
            }
        }
        return null
    }

    private fun cacheKey(dtcCode: String, languageCode: String): String =
        "${dtcCode.trim().uppercase()}_${languageCode.trim().lowercase()}"

    companion object {
        private const val TAG = "DtcTranslationRepo"
        private const val PREFS_NAME = "tva_dtc_translation_cache"

        fun englishBundle(record: DtcRecord): TranslatedDtcBundle {
            return TranslatedDtcBundle(
                dtcCode = record.code,
                languageCode = SupportedLanguage.ENGLISH.code,
                originalEnglishDescription = record.faultDescription,
                translatedDescription = record.faultDescription,
                possibleCauses = record.possibleCauses,
                symptoms = record.symptoms,
                diagnosticProcedure = record.diagnosticChecks.map { chk ->
                    "Step ${chk.step} — ${chk.title}: ${chk.procedure} (${chk.toolRequired} | Target: ${chk.expectedReading})"
                },
                repairSolutions = record.correctiveActions,
                safetyPrecautions = record.safetyWarnings,
                sourceLabel = "OEM English Specification",
                isAiGenerated = false
            )
        }
    }
}

internal object CuratedDtcTranslations {
    val bundles: Map<String, TranslatedDtcBundle> = mapOf(
        "P0400_HI" to TranslatedDtcBundle(
            dtcCode = "P0400",
            languageCode = "hi",
            originalEnglishDescription = "Exhaust Gas Recirculation (EGR) Flow Malfunction — Insufficient Delta Flow",
            translatedDescription = "एग्जॉस्ट गैस रीसर्कुलेशन (EGR) सिस्टम में गैस के प्रवाह से जुड़ी खराबी — बहाव सामान्य से कम है।",
            possibleCauses = listOf(
                "EGR वाल्व की सीट और पिन में भारी कार्बन (कालिख) जमा होना",
                "EGR गैस कूलर कोर में सूखा कार्बन जमने से गैस का रास्ता बंद होना",
                "EGR पोज़िशन सेंसर (पोटेंशियोमीटर) का सिग्नल 0.5V से 4.5V की रेंज से बाहर होना",
                "फ्लाईव्हील हाउसिंग के पास 5-पिन वायरिंग हार्नेस का कटना या ढीला संपर्क"
            ),
            symptoms = listOf(
                "JCB डिजिटल मीटर पर इंजन वार्निंग लाइट जलना",
                "भारी खुदाई के समय इंजन की ताकत (टॉर्क) 75% तक सीमित हो जाना",
                "लोडर बूम उठाते समय साइलेंसर से अधिक काला धुआँ निकलना",
                "LiveLink अलर्ट: एग्जॉस्ट उत्सर्जन सिस्टम की कार्यक्षमता कम"
            ),
            diagnosticProcedure = listOf(
                "स्टेप 1 — EGR 5V रेफ़रेंस और सिग्नल जाँच: 5-पिन प्लग निकालें, पिन 1 पर 5.00V ± 0.05V और पिन 3 पर बंद स्थिति में 0.65-0.95V तथा खुली स्थिति में 4.10-4.45V चेक करें (Fluke 87V मल्टीमीटर)।",
                "स्टेप 2 — EGR कूलर जाँच: क्रॉस-ओवर पाइप खोलकर स्टेनलेस कूलर ट्यूब में कार्बन ब्लॉकेज या कूलेंट नमी देखें।"
            ),
            repairSolutions = listOf(
                "बैटरी आइसोलेटर स्विच बंद करें और एग्जॉस्ट को 45 मिनट तक ठंडा होने दें।",
                "EGR वाल्व बॉडी को अल्ट्रासोनिक क्लीनर से साफ करें और देखें कि पिन बिना अटके आसानी से चले।",
                "यदि पोज़िशन सेंसर सिग्नल सही न मिले तो नया JCB OEM 320/07201 EGR वाल्व असेंबली लगाएँ।",
                "स्कैनर (ServiceMaster) से EGR एडैप्टेशन रीसेट करें।"
            ),
            safetyPrecautions = listOf(
                "गर्म हिस्सा: EGR मैनिफोल्ड 350°C से अधिक गर्म रहता है — काम शुरू करने से पहले पूरी तरह ठंडा होने दें।",
                "वाल्व की सीलिंग सतह को तेज़ लोहे के ब्लेड से कभी न खुरचें।"
            ),
            sourceLabel = "TVA प्रमाणित हिंदी वर्कशॉप मैनुअल",
            isAiGenerated = false
        ),
        "P0400_GU" to TranslatedDtcBundle(
            dtcCode = "P0400",
            languageCode = "gu",
            originalEnglishDescription = "Exhaust Gas Recirculation (EGR) Flow Malfunction — Insufficient Delta Flow",
            translatedDescription = "એક્ઝોસ્ટ ગેસ રીસર્ક્યુલેશન (EGR) સિસ્ટમમાં ગેસના પ્રવાહ સંબંધિત ખામી.",
            possibleCauses = listOf(
                "EGR વાલ્વની અંદર વધુ પડતો કાર્બન (કાળી મેશ) જમા થવો",
                "EGR કૂલરની પાઇપ કાર્બનથી બ્લોક થવી",
                "પોઝિશન સેન્સરનો વોલ્ટેજ 0.5V - 4.5V રેન્જની બહાર જવો",
                "5-પિન વાયરિંગ હાર્નેસ કપાયેલો કે ઢીલો હોવો"
            ),
            symptoms = listOf(
                "ડેશબોર્ડ પર એન્જિન વોર્નિંગ લાઇટ ચાલુ થવી",
                "લોડ વખતે એન્જિનનો પાવર 75% સુધી ઘટી જવો",
                "એક્ઝોસ્ટમાંથી વધુ પડતો કાળો ધુમાડો નીકળવો"
            ),
            diagnosticProcedure = listOf(
                "પગલું 1 — EGR 5V સપ્લાય તપાસ: મલ્ટિમીટરથી પિન 1 પર 5.00V અને પિન 3 પર 0.65-0.95V (બંધ) થી 4.10-4.45V (ખુલ્લું) તપાસો.",
                "પગલું 2 — EGR કૂલર તપાસ: પાઇપ ખોલીને અંદર કાર્બન બ્લોકેજની તપાસ કરો."
            ),
            repairSolutions = listOf(
                "બેટરી સ્વીચ બંધ કરી એન્જિન 45 મિનિટ ઠંડું થવા દો.",
                "EGR વાલ્વને યોગ્ય કેમિકલથી સાફ કરો અથવા JCB OEM 320/07201 બદલો.",
                "ડાયગ્નોસ્ટિક ટૂલથી EGR એડેપ્ટેશન રીસેટ કરો."
            ),
            safetyPrecautions = listOf(
                "ગરમ ભાગ: EGR મેનિફોલ્ડ 350°C થી વધુ ગરમ હોય છે — ઠંડું થયા પછી જ કામ કરો."
            ),
            sourceLabel = "TVA ગુજરાતી વર્કશોપ સંદર્ભ",
            isAiGenerated = false
        ),
        "P0299_HI" to TranslatedDtcBundle(
            dtcCode = "P0299",
            languageCode = "hi",
            originalEnglishDescription = "Turbocharger / Supercharger 'A' Underboost Condition",
            translatedDescription = "टर्बोचार्जर द्वारा बनाया गया बूस्ट प्रेशर तय सीमा से कम है (अंडरबूस्ट स्थिति)।",
            possibleCauses = listOf(
                "इंटरकूलर के रबर या सिलिकॉन होज़ में दरार या क्लैंप का ढीला होना",
                "VGT टर्बोचार्जर के अंदर वेन का कार्बन से जाम होना",
                "वैक्यूम मॉड्यूलेटर डायफ्राम का फटना या MAP सेंसर पोर्ट में कालिख भरना"
            ),
            symptoms = listOf(
                "हाईवे पर ओवरटेक करते समय 2500 RPM पर गाड़ी लिम्प-होम मोड में जाना",
                "एक्सीलेटर दबाने पर इंजन बे से तेज़ हवा लीक (सीटी जैसी) की आवाज़ आना",
                "चढ़ाई पर पिकअप कम होना और काले धुएँ का निकलना"
            ),
            diagnosticProcedure = listOf(
                "स्टेप 1 — चार्ज-एयर स्मोक लीक टेस्ट: टर्बो इनलेट बंद कर 1.2 Bar हवा और स्मोक से होज़ में लीक जांचें।",
                "स्टेप 2 — VGT एक्चुएटर स्ट्रोक जाँच: स्कैन टूल से Actuator को 0% से 100% चलाकर 12-14 mm पूरा मूवमेंट देखें।"
            ),
            repairSolutions = listOf(
                "फटा हुआ इंटरकूलर होज़ बदलें और स्टेनलेस T-बोल्ट क्लैंप कसें।",
                "जाम VGT रिंग को डी-कार्बनाइज़ करें या खराब Actuator बदलें।",
                "इंटेक मैनिफोल्ड पर MAP Sensor का पोर्ट साफ करें।"
            ),
            safetyPrecautions = listOf(
                "टर्बाइन हाउसिंग के पास हाथ लगाने से पहले टर्बो को पूरी तरह ठंडा होने दें।"
            ),
            sourceLabel = "TVA प्रमाणित हिंदी वर्कशॉप मैनुअल",
            isAiGenerated = false
        ),
        "P0341_HI" to TranslatedDtcBundle(
            dtcCode = "P0341",
            languageCode = "hi",
            originalEnglishDescription = "Camshaft Position (CMP) Sensor Signal Range / Synchronisation Loss",
            translatedDescription = "कैमशाफ्ट पोज़िशन Sensor (CMP) और क्रैंकशाफ्ट Sensor के सिग्नल का तालमेल (सिंक्रोनाइज़ेशन) टूट गया है।",
            possibleCauses = listOf(
                "Sensor टिप और गियर व्हील के बीच का गैप 1.2 mm से अधिक होना",
                "Sensor के चुंबकीय सिरे पर लोहे के बारीक कण चिपकना",
                "सिलेंडर हेड के पीछे 3-पिन कनेक्टर में नमी या जंग लगना"
            ),
            symptoms = listOf(
                "इंजन स्टार्ट होने में सामान्य से अधिक समय (8 से 15 सेकंड) लगना",
                "भारी लोड पर 2200 RPM के आसपास इंजन का अचानक बंद पड़ना",
                "सिलेंडर #1 के फ्यूल इंजेक्शन टाइमिंग का सिंक खोना"
            ),
            diagnosticProcedure = listOf(
                "स्टेप 1 — एयर गैप जाँच: 10mm बोल्ट खोलकर Sensor की नोक साफ करें और फीलर गेज से 0.6 mm से 1.0 mm गैप पक्का करें।",
                "स्टेप 2 — 5V सप्लाई व सिग्नल: क्रैंकिंग के समय पिन 1 पर 5V और पिन 3 पर 0V-5V सिग्नल वेव चेक करें।"
            ),
            repairSolutions = listOf(
                "गैप बढ़ाने वाले अतिरिक्त O-रिंग हटाकर माउंटिंग जगह साफ करें।",
                "खराब Hall Sensor को JCB पार्ट 320/04038 से बदलें (9.5 Nm पर कसें)।",
                "ECM फॉल्ट मेमोरी क्लियर करके 2-सेकंड में कोल्ड स्टार्ट जांचें।"
            ),
            safetyPrecautions = listOf(
                "सिलेंडर हेड के पीछे हाथ डालने से पहले स्टार्टर रिले को अलग करें।"
            ),
            sourceLabel = "TVA प्रमाणित हिंदी वर्कशॉप मैनुअल",
            isAiGenerated = false
        ),
        "JCB-2001_HI" to TranslatedDtcBundle(
            dtcCode = "JCB-2001",
            languageCode = "hi",
            originalEnglishDescription = "Main Hydraulic Relief Valve (MRV) Low System Pressure / Boom Lift Drift",
            translatedDescription = "मेन हाइड्रोलिक रिलीफ वाल्व (MRV) सिस्टम में दबाव सामान्य से कम है — बूम धीरे उठता है।",
            possibleCauses = listOf(
                "MRV पायलट स्प्रिंग का कमजोर होना या Viton O-रिंग सील कट जाना",
                "हाइड्रोलिक टैंक का 100-मेश सक्शन स्ट्रेनर कचरे से जाम होना",
                "Parker ट्विन गियर पंप के अंदरूनी गियर घिस जाना"
            ),
            symptoms = listOf(
                "बकेट में लोड होने पर बूम और लोडर बहुत धीरे उठना",
                "मेन हाइड्रोलिक पंप से तेज़ सीटी या घर्षण जैसी आवाज़ आना",
                "30 मिनट चलने के अंदर हाइड्रोलिक ऑयल 88°C से अधिक गर्म होना"
            ),
            diagnosticProcedure = listOf(
                "स्टेप 1 — स्टॉल प्रेशर टेस्ट: 400-Bar गेज लगाकर 1500 RPM पर बकेट स्टॉल करें; सामान्य प्रेशर 250 ± 5 Bar होना चाहिए।",
                "स्टेप 2 — रिटर्न फ़िल्टर जाँच: फ़िल्टर में पीतल या एल्यूमीनियम के कण देखें।"
            ),
            repairSolutions = listOf(
                "प्रेशर गेज देखते हुए MRV स्क्रू को क्लॉकवाइज एडजस्ट करें (1/4 चक्कर ≈ 12 Bar)।",
                "यदि दबाव 180 Bar से ऊपर न जाए तो नया JCB OEM 25/222658 MRV कार्ट्रिज लगाएँ।",
                "सक्शन स्ट्रेनर साफ करके ISO VG 46 HP Plus हाइड्रोलिक ऑयल पूरा करें।"
            ),
            safetyPrecautions = listOf(
                "हाई प्रेशर ऑयल खतरा: पाइप खोलने से पहले बूम व लोडर को जमीन पर टिका दें और इंजन बंद कर लीवर चलाकर प्रेशर रिलीज़ करें।"
            ),
            sourceLabel = "TVA प्रमाणित हिंदी वर्कशॉप मैनुअल",
            isAiGenerated = false
        ),
        "JCB-SOL-04_HI" to TranslatedDtcBundle(
            dtcCode = "JCB-SOL-04",
            languageCode = "hi",
            originalEnglishDescription = "Transmission Forward Solenoid Coil Open Circuit / Short to Ground",
            translatedDescription = "ट्रांसमिशन के फॉरवर्ड सोलेनॉइड कॉइल में इलेक्ट्रिकल सर्किट टूट गया है (Open Circuit) या वायरिंग ग्राउंड से शॉर्ट है।",
            possibleCauses = listOf(
                "गियरबॉक्स वाल्व पर लगी 12V फॉरवर्ड सोलेनॉइड कॉइल का जलना या ओपन होना",
                "स्टीयरिंग कॉलम के FNR शटल लीवर के अंदर तार टूटना",
                "केबिन फ्यूज़ बोर्ड में 15A ट्रांसमिशन फ्यूज़ F7 का उड़ जाना"
            ),
            symptoms = listOf(
                "मशीन रिवर्स (पीछे) चलती है लेकिन आगे (फॉरवर्ड) गियर नहीं पकड़ती",
                "डैशबोर्ड पर ट्रांसमिशन अलार्म बज़र और लाल लाइट चालू होना"
            ),
            diagnosticProcedure = listOf(
                "स्टेप 1 — कॉइल रेजिस्टेंस जाँच: 2-पिन प्लग निकालकर मल्टीमीटर से रेजिस्टेंस मापें; सही मान 8.5 से 10.5 Ohm होना चाहिए।",
                "स्टेप 2 — 12V सप्लाई टेस्ट: पार्किंग ब्रेक लगाकर चाबी ON में फॉरवर्ड गियर डालें और 11.8V - 12.6V चेक करें।"
            ),
            repairSolutions = listOf(
                "कॉइल की पुष्टि के लिए फॉरवर्ड और रिवर्स कॉइल की अदला-बदली करके देखें।",
                "खराब होने पर नई JCB OEM 477/00824 सोलेनॉइड कॉइल लगाएँ और कटी वायरिंग रिपेयर करें।"
            ),
            safetyPrecautions = listOf(
                "लाइव टेस्टिंग से पहले चारों पहियों के नीचे स्टॉपर (चॉक) जरूर लगाएँ।"
            ),
            sourceLabel = "TVA प्रमाणित हिंदी वर्कशॉप मैनुअल",
            isAiGenerated = false
        ),
        "P0AA6_HI" to TranslatedDtcBundle(
            dtcCode = "P0AA6",
            languageCode = "hi",
            originalEnglishDescription = "Hybrid / EV Battery Voltage System Isolation Fault (< 500 Ohm/Volt)",
            translatedDescription = "हाई-वोल्टेज EV बैटरी सिस्टम (320V-400V) और चेसिस के बीच इलेक्ट्रिकल आइसोलेशन कमजोर हो गया है।",
            possibleCauses = listOf(
                "ऑरेंज हाई-वोल्टेज AC कंप्रेसर या PTC हीटर प्लग में पानी या नमी जाना",
                "बैटरी पैक कूलिंग प्लेट के अंदर कूलेंट का रिसाव",
                "सब-फ्रेम से रगड़ खाने के कारण हाई-वोल्टेज केबल की ऊपरी परत कटना"
            ),
            symptoms = listOf(
                "मीटर पर लाल HV आइसोलेशन चेतावनी दिखना और गाड़ी का READY मोड बंद होना",
                "गहरे पानी या प्रेशर वॉश के बाद मुख्य कॉन्टैक्टर का बंद न होना"
            ),
            diagnosticProcedure = listOf(
                "स्टेप 1 — 0V लॉकआउट व मेगर टेस्ट: MSD प्लग निकालकर 10 मिनट रुकें, 0V DC जांचें, फिर 500V DC पर आइसोलेशन मापें (स्वस्थ मान > 200 MOhm)।",
                "स्टेप 2 — ब्रांच आइसोलेशन टेस्ट: बारी-बारी से PTC हीटर, AC कंप्रेसर और OBC प्लग हटाकर लीक भाग पहचानें।"
            ),
            repairSolutions = listOf(
                "नमी वाले HV कनेक्टर सुखाएँ और खराब IP67 सिलिकॉन सील बदलें।",
                "जिस हिस्से में अंदरूनी लीकेज मिले उसे बदलें और BMS से फॉल्ट रीसेट करें।"
            ),
            safetyPrecautions = listOf(
                "जानलेवा हाई-वोल्टेज (320V-800V DC): ऑरेंज केबल छूने से पहले Class 0 (1000V) इंसुलेटेड दस्ताने पहनें और MSD प्लग अवश्य निकालें।"
            ),
            sourceLabel = "TVA प्रमाणित हिंदी वर्कशॉप मैनुअल",
            isAiGenerated = false
        ),
        "P0562_HI" to TranslatedDtcBundle(
            dtcCode = "P0562",
            languageCode = "hi",
            originalEnglishDescription = "12V Auxiliary Low-Voltage Bus Under-Voltage (< 11.2V)",
            translatedDescription = "गाड़ी की 12V ऑक्सिलरी बैटरी में वोल्टेज सामान्य सीमा (< 11.2V) से कम है।",
            possibleCauses = listOf(
                "12V ऑक्सिलरी बैटरी का कमजोर होना या लोड टेस्ट में फेल होना",
                "DC-DC कन्वर्टर का आउटपुट फ्यूज़ उड़ना",
                "चेसिस ग्राउंड पॉइंट G102 पर जंग लगकर संपर्क कमजोर होना"
            ),
            symptoms = listOf(
                "12V बैटरी लो चेतावनी के साथ मुख्य HV कॉन्टैक्टर चालू न होना",
                "पावर स्टीयरिंग सख्त होना और स्क्रीन का बार-बार रीस्टार्ट होना"
            ),
            diagnosticProcedure = listOf(
                "स्टेप 1 — DC-DC चार्जिंग आउटपुट: READY मोड में हेडलाइट व ब्लोअर चलाकर बैटरी पर 13.8V से 14.4V की जांच करें।"
            ),
            repairSolutions = listOf(
                "कमजोर 12V AGM बैटरी बदलें और ग्राउंड टर्मिनल को अच्छी तरह साफ करके कसें।",
                "DC-DC कन्वर्टर का फ्यूज़ जांचें और VCU/BMS कोड क्लियर करें।"
            ),
            safetyPrecautions = listOf(
                "दूसरी गाड़ी के अल्टरनेटर से EV को सीधे जंप-स्टार्ट करने से बचें।"
            ),
            sourceLabel = "TVA प्रमाणित हिंदी वर्कशॉप मैनुअल",
            isAiGenerated = false
        ),
        "P0300_HI" to TranslatedDtcBundle(
            dtcCode = "P0300",
            languageCode = "hi",
            originalEnglishDescription = "Random / Multiple Cylinder Misfire Detected",
            translatedDescription = "इंजन के एक से अधिक सिलेंडरों में मिसफायर (कंपन और पावर की कमी) पाया गया है।",
            possibleCauses = listOf(
                "स्पार्क प्लग का खराब होना या इग्निशन कॉइल बूट में लीकेज",
                "फ्यूल सिस्टम में ईंधन का दबाव कम होना या इंजेक्टर नोज़ल जाम होना",
                "इंटेक मैनिफोल्ड या PCV पाइप में वैक्यूम लीकेज"
            ),
            symptoms = listOf(
                "एक्सीलेटर देने पर चेक इंजन लाइट (MIL) का चमकना (ब्लिंक करना)",
                "आइडल पर इंजन का बहुत ज्यादा कांपना और पिकअप टूटना",
                "साइलेंसर से बिना जले पेट्रोल/डीजल की गंध आना"
            ),
            diagnosticProcedure = listOf(
                "स्टेप 1 — OBD-II लाइव डेटा जाँच: स्कैनर पर हर सिलेंडर का मिसफायर काउंट और फ्यूल रेल प्रेशर (पेट्रोल 3.5 Bar / CRDi 280 Bar) जांचें।"
            ),
            repairSolutions = listOf(
                "घिसे हुए स्पार्क प्लग (22-25 Nm टॉर्क) और फटे इग्निशन कॉइल बूट बदलें।",
                "खराब फ्यूल इंजेक्टर को अल्ट्रासोनिक साफ करें या Bosch OEM पार्ट से बदलें।"
            ),
            safetyPrecautions = listOf(
                "यदि चेक इंजन लाइट लगातार ब्लिंक कर रही हो तो गाड़ी न चलाएँ — कच्चा ईंधन कैटेलिटिक कन्वर्टर को पिघला सकता है।"
            ),
            sourceLabel = "TVA प्रमाणित हिंदी वर्कशॉप मैनुअल",
            isAiGenerated = false
        ),
        "P0171_HI" to TranslatedDtcBundle(
            dtcCode = "P0171",
            languageCode = "hi",
            originalEnglishDescription = "System Too Lean (Bank 1) — Long Term Fuel Trim > +25%",
            translatedDescription = "बैंक 1 में हवा और ईंधन के मिश्रण में ईंधन कम है (System Too Lean)।",
            possibleCauses = listOf(
                "MAF (Mass Air Flow) Sensor पर धूल या तेल की परत जमना",
                "इंटेक होज़ या ब्रेक बूस्टर पाइप से बिना मापी हवा (वैक्यूम लीक) अंदर जाना",
                "फ्यूल पंप का दबाव सामान्य (< 2.8 Bar) से कम होना"
            ),
            symptoms = listOf(
                "इंजन आइडल RPM का बार-बार ऊपर-नीचे (650 से 1100 RPM) होना",
                "खड़ी गाड़ी को आगे बढ़ाते समय झटका लगना"
            ),
            diagnosticProcedure = listOf(
                "स्टेप 1 — आइडल बनाम 2500 RPM टेस्ट: स्कैनर पर STFT/LTFT देखें; यदि 2500 RPM पर ठीक हो जाए तो वैक्यूम लीक है, अन्यथा फ्यूल पंप या MAF Sensor जांचें।"
            ),
            repairSolutions = listOf(
                "MAF Sensor को केवल विशेष MAF क्लीनर स्प्रे से साफ करें (तार को हाथ न लगाएँ)।",
                "फटी हुई रबर इंटेक पाइप या PCV वाल्व बदलें।"
            ),
            safetyPrecautions = listOf(
                "ज्वलनशील क्लीनर स्प्रे को गर्म एग्जॉस्ट मैनिफोल्ड से दूर रखें।"
            ),
            sourceLabel = "TVA प्रमाणित हिंदी वर्कशॉप मैनुअल",
            isAiGenerated = false
        ),
        "SPN-3251_HI" to TranslatedDtcBundle(
            dtcCode = "SPN-3251",
            languageCode = "hi",
            originalEnglishDescription = "DPF Differential Pressure Above Normal — Soot Load Critical (FMI 0)",
            translatedDescription = "DPF (डीज़ल पार्टिकुलेट फिल्टर) में डिफरेंशियल प्रेशर सामान्य से अधिक है — कालिख की मात्रा गंभीर स्तर पर है।",
            possibleCauses = listOf(
                "छोटी दूरी के कारण DPF रीजनरेशन प्रक्रिया का बार-बार अधूरा रहना",
                "Delta-P Sensor से जुड़ी स्टील की प्रेशर पाइप में कालिख भर जाना",
                "7th इंजेक्टर (HC डोज़र वाल्व) में खराबी"
            ),
            symptoms = listOf(
                "मीटर पर DPF रीजनरेशन लाइट ब्लिंक करना और इंजन की ताकत 60% रह जाना",
                "लोड के समय एग्जॉस्ट बैकप्रेशर 180 mbar से ऊपर जाना"
            ),
            diagnosticProcedure = listOf(
                "स्टेप 1 — Delta-P Sensor ज़ीरो जांच: इंजन बंद (चाबी ON) स्थिति में J1939 स्कैनर पर प्रेशर 0.0 ± 0.4 kPa होना चाहिए; साफ आइडल पर < 3.5 kPa।"
            ),
            repairSolutions = listOf(
                "Delta-P Sensor की दोनों स्टील व सिलिकॉन पाइप को अंदर से साफ करें या बदलें।",
                "खुली कंक्रीट जगह पर खड़ी गाड़ी में सर्विस DPF रीजनरेशन पूरा करें और इंजन ऑयल जांचें।"
            ),
            safetyPrecautions = listOf(
                "आग लगने का खतरा: सर्विस रीजनरेशन के दौरान साइलेंसर से 600°C से अधिक गर्म गैस निकलती है — सूखी घास या ईंधन से कम से कम 5 मीटर दूर पार्क करें।"
            ),
            sourceLabel = "TVA प्रमाणित हिंदी वर्कशॉप मैनुअल",
            isAiGenerated = false
        )
    )
}
