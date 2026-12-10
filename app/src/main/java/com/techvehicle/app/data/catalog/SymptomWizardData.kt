package com.techvehicle.app.data.catalog

import com.techvehicle.app.data.model.RecordedBenchTest
import com.techvehicle.app.data.model.SymptomOption
import com.techvehicle.app.data.model.SynthesisDossier
import com.techvehicle.app.data.model.TestBenchmark
import com.techvehicle.app.data.model.VehicleMachineSpec

object SymptomWizardData {

    val verifiedModels: List<VehicleMachineSpec> = listOf(
        VehicleMachineSpec(
            id = "jcb-3dx-super",
            name = "JCB 3DX Super EcoXcellence",
            machineType = "JCB",
            subCategory = "Backhoe Loader",
            yearRange = "2019 - 2026",
            powertrain = "JCB EcoMAX 444 CRDi Diesel 74HP / 55kW BS4",
            systemVoltage = "12V DC (Alternator 95A / Battery 110Ah)",
            nominalPressureOrBoost = "250 ± 5 Bar Main Relief Valve (MRV) @ 1500 RPM",
            fluidOrBatteryType = "ISO VG 46 Hydraulic Fluid HP Plus",
            canBusSpec = "250 kbps SAE J1939 (60 Ohm Terminated)",
            ecuArchitecture = "JCB LiveLink + Delphi/Bosch ECM"
        ),
        VehicleMachineSpec(
            id = "jcb-4dx-powershift",
            name = "JCB 4DX 4WD Powershift",
            machineType = "JCB",
            subCategory = "Backhoe Loader",
            yearRange = "2020 - 2026",
            powertrain = "JCB EcoMAX 448 Turbo CRDi 91HP / 68kW",
            systemVoltage = "12V DC Heavy Duty Harness",
            nominalPressureOrBoost = "250 Bar MRV / 280 Bar Boom ARV",
            fluidOrBatteryType = "JCB Hydraulic HP 46 + Transmission Fluid EP",
            canBusSpec = "250 kbps SAE J1939",
            ecuArchitecture = "JCB Machine Control Unit (MECU) + CRDi ECM"
        ),
        VehicleMachineSpec(
            id = "jcb-3cx-stage-v",
            name = "JCB 3CX Stage V / CEV-V",
            machineType = "JCB",
            subCategory = "Stage V Backhoe",
            yearRange = "2021 - 2026",
            powertrain = "JCB 430 DieselMAX Stage V with DPF & SCR (75HP)",
            systemVoltage = "12V DC Smart Alternator",
            nominalPressureOrBoost = "DEF 5.0 Bar; DPF Delta-P < 15 mbar idle",
            fluidOrBatteryType = "ULSD Diesel + AUS32 AdBlue DEF",
            canBusSpec = "500 / 250 kbps Dual CAN Gateway",
            ecuArchitecture = "Bosch MD1 ECM + DEF Dosing Control Unit"
        ),
        VehicleMachineSpec(
            id = "car-mahindra-scorpio",
            name = "Mahindra Scorpio-N / XUV700 2.2 mHawk",
            machineType = "CAR",
            subCategory = "CRDi Diesel SUV",
            yearRange = "2022 - 2026",
            powertrain = "2.2L mHawk CRDi VGT Turbo Diesel (175 PS)",
            systemVoltage = "12V DC (Run: 13.8V - 14.4V)",
            nominalPressureOrBoost = "Rail: 280 Bar Idle / 1800 Bar Peak; Boost: 2.3 Bar Abs",
            fluidOrBatteryType = "BS6 Diesel + AdBlue SCR",
            canBusSpec = "500 kbps ISO 11898 OBD-II Pins 6 & 14",
            ecuArchitecture = "Bosch EDC17C55 / MD1CS018 ECM"
        ),
        VehicleMachineSpec(
            id = "car-tata-nexon-ev",
            name = "Tata Nexon EV Max (40.5 / 45 kWh)",
            machineType = "CAR",
            subCategory = "Electric SUV",
            yearRange = "2022 - 2026",
            powertrain = "Ziptron PMSM Traction Motor (143 PS / 250 Nm)",
            systemVoltage = "HV Bus: 320V - 350V DC; Aux: 12V AGM",
            nominalPressureOrBoost = "HV Isolation > 500 Ohm/V (> 200 MOhm healthy)",
            fluidOrBatteryType = "Liquid-Cooled LFP High-Voltage Pack",
            canBusSpec = "500 kbps VCU + BMS Private CAN",
            ecuArchitecture = "Ziptron VCU + Master BMS + OBC/DC-DC"
        ),
        VehicleMachineSpec(
            id = "car-maruti-swift",
            name = "Maruti Suzuki Swift / Baleno 1.2 DualJet",
            machineType = "CAR",
            subCategory = "Petrol Hatchback",
            yearRange = "2020 - 2026",
            powertrain = "1.2L K12N Dual-VVT Multi-Point Petrol (90 PS)",
            systemVoltage = "12V DC EFB Stop-Start Battery",
            nominalPressureOrBoost = "Fuel Rail: 3.5 Bar; Intake Vacuum: 18-21 inHg",
            fluidOrBatteryType = "RON 91+ Unleaded Petrol",
            canBusSpec = "500 kbps ISO 15765-4 CAN",
            ecuArchitecture = "Bosch / Denso 32-Bit ECM + Electronic Throttle"
        )
    )

    val symptomCatalog: List<SymptomOption> = listOf(
        SymptomOption(
            id = "sym-jcb-slow-boom",
            label = "Slow loader / backhoe boom lift & weak digging breakout force",
            category = "Hydraulics",
            applicableTo = "JCB",
            severityHint = "HIGH",
            suspectedSystem = "250-Bar Main Relief Valve (MRV) or Hydraulic Tandem Pump",
            linkedDtcCodes = listOf("JCB-2001")
        ),
        SymptomOption(
            id = "sym-jcb-no-forward",
            label = "Machine will not move forward (Reverse works or FNR dead)",
            category = "Transmission",
            applicableTo = "JCB",
            severityHint = "HIGH",
            suspectedSystem = "Forward Transmission Solenoid Coil or FNR Column Switch",
            linkedDtcCodes = listOf("JCB-SOL-04")
        ),
        SymptomOption(
            id = "sym-jcb-long-crank",
            label = "Long diesel cranking (8-15s) or sudden stall under heavy load",
            category = "Engine & Fuel",
            applicableTo = "JCB",
            severityHint = "HIGH",
            suspectedSystem = "Camshaft Position Sensor Sync or Common Rail Fuel Pressure",
            linkedDtcCodes = listOf("P0341", "P0400")
        ),
        SymptomOption(
            id = "sym-jcb-black-smoke",
            label = "Heavy black exhaust soot & 75% torque derate warning",
            category = "Engine & Fuel",
            applicableTo = "JCB",
            severityHint = "MEDIUM",
            suspectedSystem = "EGR Valve Carbon Restriction or Blocked DPF Impulse Pipe",
            linkedDtcCodes = listOf("P0400", "SPN-3251")
        ),
        SymptomOption(
            id = "sym-car-misfire",
            label = "Engine jerking / rough idle & flashing Check Engine Light",
            category = "Engine & Fuel",
            applicableTo = "CAR",
            severityHint = "HIGH",
            suspectedSystem = "Cylinder Ignition Coils, Spark Plugs, or Piezo Injectors",
            linkedDtcCodes = listOf("P0300", "P0171")
        ),
        SymptomOption(
            id = "sym-car-underboost",
            label = "Sluggish highway pickup, air whoosh sound & limp mode at 2500 RPM",
            category = "Engine & Fuel",
            applicableTo = "CAR",
            severityHint = "MEDIUM",
            suspectedSystem = "VGT Turbocharger Vanes or Split Intercooler Silicone Hose",
            linkedDtcCodes = listOf("P0299")
        ),
        SymptomOption(
            id = "sym-ev-no-ready",
            label = "EV refuses READY mode — HV Isolation or 12V Battery Low alert",
            category = "EV High Voltage",
            applicableTo = "CAR",
            severityHint = "CRITICAL",
            suspectedSystem = "HV Pack Isolation (<500 Ohm/V) or 12V Aux DC-DC Charging",
            linkedDtcCodes = listOf("P0AA6", "P0562")
        ),
        SymptomOption(
            id = "sym-both-can-drop",
            label = "Multiple ECU communication loss / cluster gauges sweeping",
            category = "Electrical & CAN",
            applicableTo = "BOTH",
            severityHint = "HIGH",
            suspectedSystem = "CAN-H / CAN-L Termination Bus or Loose Chassis Ground",
            linkedDtcCodes = listOf("P0562", "SPN-3251")
        )
    )

    val testBenchmarks: List<TestBenchmark> = listOf(
        TestBenchmark(
            id = "bench-jcb-mrv",
            name = "JCB Main Relief Valve (MRV) Stall Pressure",
            applicableTo = "JCB",
            unit = "Bar",
            minNominal = 245.0,
            maxNominal = 255.0,
            toolRequired = "0-400 Bar Hydraulic Test Gauge",
            failureInterpretationLow = "MRV spring fatigued, blown O-ring, or tandem pump wear — causes slow boom lift.",
            failureInterpretationHigh = "MRV stuck closed — dangerous overpressure risk to hoses & pump housing!"
        ),
        TestBenchmark(
            id = "bench-jcb-solenoid",
            name = "Transmission Forward Solenoid Coil Resistance",
            applicableTo = "JCB",
            unit = "Ohm",
            minNominal = 8.5,
            maxNominal = 10.5,
            toolRequired = "Digital Multimeter (200 Ohm range)",
            failureInterpretationLow = "Internal shorted solenoid coil turns — blows transmission fuse.",
            failureInterpretationHigh = "Open circuit coil winding — solenoid cannot actuate clutch pack."
        ),
        TestBenchmark(
            id = "bench-crdi-rail",
            name = "Common Rail Diesel Idle Fuel Pressure",
            applicableTo = "BOTH",
            unit = "Bar",
            minNominal = 250.0,
            maxNominal = 330.0,
            toolRequired = "OBD-II / J1939 Live Rail PID",
            failureInterpretationLow = "Excessive injector back-leakage, clogged fuel filter, or weak IMV suction valve.",
            failureInterpretationHigh = "Stuck-closed rail pressure regulator (DRV) — triggers harsh diesel knock."
        ),
        TestBenchmark(
            id = "bench-12v-charging",
            name = "12V Charging / DC-DC Output Voltage (Loaded)",
            applicableTo = "BOTH",
            unit = "V",
            minNominal = 13.7,
            maxNominal = 14.5,
            toolRequired = "CAT III Digital Multimeter",
            failureInterpretationLow = "Failing alternator rectifier / EV DC-DC converter or high ground cable drop.",
            failureInterpretationHigh = "Faulty voltage regulator overcharging 12V battery."
        ),
        TestBenchmark(
            id = "bench-can-term",
            name = "CAN-H to CAN-L Termination Resistance (Key OFF)",
            applicableTo = "BOTH",
            unit = "Ohm",
            minNominal = 58.0,
            maxNominal = 62.0,
            toolRequired = "Digital Multimeter (Battery Disconnected)",
            failureInterpretationLow = "Short between CAN-High and CAN-Low twisted pair (< 50 Ohm).",
            failureInterpretationHigh = "120 Ohm reading means one terminating ECU/resistor is open-circuit."
        ),
        TestBenchmark(
            id = "bench-ev-iso",
            name = "EV High-Voltage Pack Isolation to Chassis",
            applicableTo = "CAR",
            unit = "MOhm",
            minNominal = 20.0,
            maxNominal = 999.0,
            toolRequired = "500V/1000V Insulation Megohmmeter",
            failureInterpretationLow = "CRITICAL HV LEAKAGE (< 20 MOhm) in AC compressor, PTC heater, or battery pack!",
            failureInterpretationHigh = "Excellent insulation integrity."
        )
    )

    fun synthesizeDossier(
        model: VehicleMachineSpec,
        selectedSymptoms: List<SymptomOption>,
        enteredDtcs: List<String>,
        benchTests: List<RecordedBenchTest>
    ): SynthesisDossier {
        val confirmed = mutableListOf<String>()
        val hypotheses = mutableListOf<String>()
        val steps = mutableListOf<String>()
        val safety = mutableListOf<String>()
        val parts = mutableListOf<String>()

        // 1. Evaluate physical test measurements first (deterministic proof)
        benchTests.forEach { test ->
            if (test.isOutOfSpec) {
                confirmed.add("Measured ${test.benchmark.name}: ${test.deviationSummary}")
            }
        }

        // 2. Correlate entered DTC codes with verified database
        enteredDtcs.forEach { code ->
            val match = DtcCatalogData.verifiedDtcRecords.firstOrNull {
                it.code.equals(code.trim(), ignoreCase = true)
            }
            if (match != null) {
                confirmed.add("Verified Fault ${match.code}: ${match.faultDescription}")
                steps.addAll(match.correctiveActions.take(2))
                safety.addAll(match.safetyWarnings)
                parts.add(match.recommendedOemPart)
            } else if (code.isNotBlank()) {
                hypotheses.add("Unverified ECU Fault Code '$code' logged — cross-check live freeze-frame PIDs.")
            }
        }

        // 3. Correlate symptoms
        selectedSymptoms.forEach { sym ->
            hypotheses.add("${sym.suspectedSystem} (from symptom: ${sym.label})")
            sym.linkedDtcCodes.forEach { linkedCode ->
                DtcCatalogData.verifiedDtcRecords.firstOrNull { it.code == linkedCode }?.let { dtc ->
                    if (parts.none { it == dtc.recommendedOemPart }) {
                        parts.add(dtc.recommendedOemPart)
                    }
                    dtc.diagnosticChecks.firstOrNull()?.let { chk ->
                        steps.add("${chk.title}: ${chk.procedure} (Target: ${chk.expectedReading})")
                    }
                }
            }
        }

        if (confirmed.isEmpty() && hypotheses.isEmpty()) {
            hypotheses.add("Baseline preventive inspection recommended for ${model.name} (${model.nominalPressureOrBoost}).")
        }
        if (steps.isEmpty()) {
            steps.add("Verify system voltage (${model.systemVoltage}) and CAN bus termination (${model.canBusSpec}).")
            steps.add("Compare primary operating parameter against OEM target: ${model.nominalPressureOrBoost}.")
        }
        if (safety.isEmpty()) {
            safety.add(
                if (model.machineType == "JCB")
                    "Lower loader & boom to ground, engage slew lock, and isolate battery switch before opening hydraulic lines."
                else
                    "Chock wheels, disconnect negative 12V post (and HV MSD on EVs) prior to component removal."
            )
        }

        val overallSeverity = when {
            selectedSymptoms.any { it.severityHint == "CRITICAL" } ||
                enteredDtcs.any { it.equals("P0AA6", true) } -> "CRITICAL"
            confirmed.isNotEmpty() || selectedSymptoms.any { it.severityHint == "HIGH" } -> "HIGH"
            else -> "MEDIUM"
        }

        return SynthesisDossier(
            model = model,
            overallSeverity = overallSeverity,
            confirmedFaults = confirmed.distinct(),
            possibleHypotheses = hypotheses.distinct(),
            prioritizedSteps = steps.distinct().take(5),
            safetyPrecautions = safety.distinct(),
            recommendedParts = parts.distinct()
        )
    }
}
