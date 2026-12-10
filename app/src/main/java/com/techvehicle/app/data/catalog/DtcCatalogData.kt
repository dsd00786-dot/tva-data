package com.techvehicle.app.data.catalog

import com.techvehicle.app.data.model.DiagnosticCheckStep
import com.techvehicle.app.data.model.DtcRecord

object DtcCatalogData {
    private val baseVerifiedRecords: List<DtcRecord> = listOf(
        DtcRecord(
            id = "JCB-P0400",
            code = "P0400",
            domain = "JCB",
            systemType = "MECHANICAL",
            categoryChar = "P",
            manufacturer = "JCB EcoMAX Tier 4 / BS4",
            compatibleModels = listOf("JCB 3DX Super EcoXcellence", "JCB 4DX 4WD Powershift", "JCB 3CX EcoMAX"),
            faultDescription = "Exhaust Gas Recirculation (EGR) Flow Malfunction — Insufficient Delta Flow",
            hindiSummary = "JCB EcoMAX इंजन के EGR वाल्व या कूलर में कार्बन जमा होने के कारण एग्जॉस्ट गैस फ्लो कम हो गया है, जिससे इंजन टॉर्क 75% पर सीमित हो जाता है।",
            severity = "MEDIUM",
            affectedSystem = "Exhaust & Emissions Gas Recirculation",
            affectedComponent = "Electronic EGR Valve Assembly & Cooler Core",
            symptoms = listOf(
                "Engine warning lamp illuminated on JCB digital cluster",
                "Engine derated to 75% peak torque under heavy trenching",
                "Excessive black soot smoke under sudden loader boom curl",
                "LiveLink alert: Exhaust Emissions System Efficiency Reduced"
            ),
            possibleCauses = listOf(
                "Heavy carbon soot clogging inside EGR valve pintle seat",
                "EGR gas cooler core restricted with crystallized carbon deposits",
                "Position feedback potentiometer track worn outside 0.5V - 4.5V range",
                "Chafed 5-pin Deutsch harness near flywheel bell housing"
            ),
            diagnosticChecks = listOf(
                DiagnosticCheckStep(
                    step = 1,
                    title = "EGR Valve 5V Reference & Feedback Sweep",
                    procedure = "Disconnect 5-pin Deutsch plug. Measure Pin 1 (5V Ref) and back-probe Pin 3 signal during manual sweep.",
                    toolRequired = "Fluke 87V Digital Multimeter",
                    expectedReading = "Ref: 5.00V ± 0.05V; Closed: 0.65-0.95V; Open: 4.10-4.45V"
                ),
                DiagnosticCheckStep(
                    step = 2,
                    title = "EGR Cooler Core Inspection",
                    procedure = "Remove EGR cross-over pipe and inspect stainless cooler tubes for soot blockage.",
                    toolRequired = "Inspection Borescope & 24mm Spanner",
                    expectedReading = "Passages clear of dry carbon crust and wet oil sludge"
                )
            ),
            correctiveActions = listOf(
                "Isolate battery rotary switch and allow exhaust to cool for 45 minutes.",
                "Ultrasonic clean EGR valve body and verify pintle returns smoothly without binding.",
                "Replace faulty EGR assembly (JCB OEM 320/07201) if feedback track jumps.",
                "Reset EGR learned adaptations via ServiceMaster or 3 complete warmup cycles."
            ),
            safetyWarnings = listOf(
                "HOT SURFACES: EGR manifold operates above 350°C — allow full cooldown.",
                "Never scrape valve sealing face with sharp steel blades."
            ),
            recommendedOemPart = "JCB OEM 320/07201 Electronic EGR Valve",
            youtubeId = "F4F_fZl5McQ",
            videoTitle = "JCB Stage V & EcoMAX EGR Valve Cleaning & Adaptation"
        ),
        DtcRecord(
            id = "JCB-P0341",
            code = "P0341",
            domain = "JCB",
            systemType = "ELECTRICAL",
            categoryChar = "P",
            manufacturer = "JCB EcoMAX 444 CRDi",
            compatibleModels = listOf("JCB 3DX", "JCB 3DX Super", "JCB 4DX Powershift", "JCB 3CX"),
            faultDescription = "Camshaft Position (CMP) Sensor Signal Range / Synchronisation Loss",
            hindiSummary = "कैमशाफ्ट पोजीशन सेंसर (CMP) और क्रैंकशाफ्ट सेंसर का सिग्नल सिंक्रोनाइज नहीं हो रहा है, जिससे इंजन लंबा सेल्फ लेता है या बंद हो जाता है।",
            severity = "HIGH",
            affectedSystem = "Engine Timing & Common Rail Injection Sync",
            affectedComponent = "Hall-Effect Camshaft Position Sensor & Trigger Wheel",
            symptoms = listOf(
                "Extended engine cranking (8-15 seconds) before firing",
                "Intermittent engine cut-out at 2200 RPM under heavy load",
                "Loss of Cylinder #1 TDC injection timing sync"
            ),
            possibleCauses = listOf(
                "Air gap between sensor tip and phonic wheel > 1.2 mm",
                "Ferrous metal debris clinging to magnetic sensor nose",
                "Corroded 3-pin AMP seal connector pins on rear cylinder head"
            ),
            diagnosticChecks = listOf(
                DiagnosticCheckStep(
                    step = 1,
                    title = "Air Gap & Ferrous Debris Check",
                    procedure = "Unbolt 10mm sensor retainer on rear head, wipe tip, and verify shim air gap.",
                    toolRequired = "10mm Socket & Feeler Gauge",
                    expectedReading = "Air gap: 0.6 mm to 1.0 mm; zero metallic paste"
                ),
                DiagnosticCheckStep(
                    step = 2,
                    title = "5V Supply & Cam/Crank Square Wave",
                    procedure = "Probe Pin 1 (5V), Pin 2 (GND), and Pin 3 (Signal) while cranking.",
                    toolRequired = "Dual-Channel Oscilloscope / DMM",
                    expectedReading = "Clean 0V-5V square wave aligned with CKP index"
                )
            ),
            correctiveActions = listOf(
                "Remove extra O-rings increasing sensor air gap and clean mounting bore.",
                "Replace faulty Hall sensor with JCB Part No. 320/04038 (torque to 9.5 Nm).",
                "Clear ECM fault memory and verify instant 2-second cold start."
            ),
            safetyWarnings = listOf(
                "Isolate starter relay before reaching behind cylinder head timing housing."
            ),
            recommendedOemPart = "JCB OEM 320/04038 Hall Camshaft Sensor",
            youtubeId = "T_wIdPqsChM",
            videoTitle = "JCB Sensor DTC Code Troubleshooting Masterclass"
        ),
        DtcRecord(
            id = "JCB-2001",
            code = "JCB-2001",
            domain = "JCB",
            systemType = "MECHANICAL",
            categoryChar = "JCB",
            manufacturer = "JCB Hydraulics",
            compatibleModels = listOf("JCB 3DX Super", "JCB 3DX Plus", "JCB 4DX", "JCB JS205"),
            faultDescription = "Main Hydraulic Relief Valve (MRV) Low System Pressure / Boom Lift Drift",
            hindiSummary = "मेन हाइड्रोलिक रिलीफ वाल्व (MRV) का प्रेशर 250 बार से कम हो गया है, जिससे बूम और लोडर धीरे उठता है तथा ऑयल गर्म होता है।",
            severity = "HIGH",
            affectedSystem = "250-Bar Main Hydraulic Loader & Backhoe Circuit",
            affectedComponent = "Parker Main Relief Valve (MRV) Cartridge & Tandem Gear Pump",
            symptoms = listOf(
                "Slow loader & backhoe boom lifting speed under bucket load",
                "High-pitched hydraulic cavitation whining from main pump",
                "Hydraulic oil temperature exceeding 88°C within 30 minutes"
            ),
            possibleCauses = listOf(
                "Fatigued MRV pilot spring or blown Viton O-ring seal",
                "Blocked 100-mesh hydraulic tank suction strainer",
                "Internal wear in Parker twin-section hydraulic gear pump"
            ),
            diagnosticChecks = listOf(
                DiagnosticCheckStep(
                    step = 1,
                    title = "Main Relief Stall Pressure Test",
                    procedure = "Connect 400-bar glycerine test gauge to main valve block test port. Stall bucket crowd at 1500 RPM.",
                    toolRequired = "0-400 Bar Hydraulic Test Gauge Kit",
                    expectedReading = "250 ± 5 Bar (3DX Super / 4DX) or 230 ± 5 Bar (Standard 3DX)"
                ),
                DiagnosticCheckStep(
                    step = 2,
                    title = "Return Filter Debris Check",
                    procedure = "Inspect hydraulic return filter element for brass or aluminum flakes.",
                    toolRequired = "Filter Strap Wrench",
                    expectedReading = "Clean pleat media without metallic shavings"
                )
            ),
            correctiveActions = listOf(
                "Adjust MRV pilot screw clockwise (1/4 turn ≈ 12 bar) while watching test gauge.",
                "If pressure refuses to climb above 180 bar, install genuine MRV cartridge 25/222658.",
                "Clean suction strainer and top up with ISO VG 46 HP Plus hydraulic oil."
            ),
            safetyWarnings = listOf(
                "HIGH PRESSURE FLUID HAZARD: Lower loader arms and backhoe boom flat to ground and cycle levers with key OFF before loosening fittings."
            ),
            recommendedOemPart = "JCB OEM 25/222658 250-Bar MRV Cartridge",
            youtubeId = "B63a_e8QxlQ",
            videoTitle = "JCB Hydraulic Pressure Testing & MRV Calibration"
        ),
        DtcRecord(
            id = "JCB-SOL-04",
            code = "JCB-SOL-04",
            domain = "JCB",
            systemType = "ELECTRICAL",
            categoryChar = "JCB",
            manufacturer = "JCB Powershift / Synchroshuttle",
            compatibleModels = listOf("JCB 3DX", "JCB 4DX Powershift", "JCB 3CX"),
            faultDescription = "Transmission Forward Solenoid Coil Open Circuit / Short to Ground",
            hindiSummary = "गियरबॉक्स के फॉरवर्ड सोलेनॉइड कॉइल में 12V सप्लाई नहीं पहुंच रही या कॉइल ओपन सर्किट है, जिससे मशीन आगे नहीं बढ़ती।",
            severity = "HIGH",
            affectedSystem = "Synchroshuttle / Powershift Transmission Control",
            affectedComponent = "12V Proportional Forward Clutch Solenoid & FNR Column Lever",
            symptoms = listOf(
                "Machine refuses to engage forward drive while reverse still works",
                "Transmission warning buzzer & red lamp active",
                "Dump switch / neutral safety lockout stuck engaged"
            ),
            possibleCauses = listOf(
                "Open 12V solenoid winding on transmission control valve",
                "Broken wire inside steering column FNR shuttle stalk",
                "Blown 15A transmission fuse F7 in cab fuse board"
            ),
            diagnosticChecks = listOf(
                DiagnosticCheckStep(
                    step = 1,
                    title = "Solenoid Coil Resistance Measurement",
                    procedure = "Unplug 2-pin Deutsch connector on forward solenoid coil and measure resistance across pins.",
                    toolRequired = "Digital Multimeter",
                    expectedReading = "8.5 Ohms to 10.5 Ohms at 25°C"
                ),
                DiagnosticCheckStep(
                    step = 2,
                    title = "12V FNR Feed Check",
                    procedure = "Engage parking brake, chock wheels, shift FNR lever Forward with key ON, probe harness plug.",
                    toolRequired = "12V Test Lamp & Multimeter",
                    expectedReading = "11.8V - 12.6V under load"
                )
            ),
            correctiveActions = listOf(
                "Swap Forward and Reverse solenoid coils temporarily to confirm coil fault.",
                "Install new JCB 12V solenoid coil Part No. 25/220804 / 477/00824.",
                "Repair chafed transmission loom and seal Deutsch boot."
            ),
            safetyWarnings = listOf(
                "Chock all four wheels and raise stabilizers/loader safely before live FNR testing."
            ),
            recommendedOemPart = "JCB OEM 477/00824 Transmission Solenoid Coil",
            youtubeId = "limvz7HwaeQ",
            videoTitle = "JCB Forward-Reverse Shuttle Solenoid Wiring Diagnosis"
        ),
        DtcRecord(
            id = "EV-P0AA6",
            code = "P0AA6",
            domain = "EV",
            systemType = "ELECTRICAL",
            categoryChar = "P",
            manufacturer = "Tata EV, BYD, Tesla, Hyundai",
            compatibleModels = listOf("Tata Nexon EV Max", "Tata Tiago EV", "BYD Atto 3", "MG ZS EV"),
            faultDescription = "Hybrid / EV Battery Voltage System Isolation Fault (< 500 Ohm/Volt)",
            hindiSummary = "हाई-वोल्टेज बैटरी पैक (320V-400V) और गाड़ी की चेसिस के बीच इंसुलेशन रेजिस्टेंस कम हो गया है (नमी या केबल लीकेज)।",
            severity = "CRITICAL",
            affectedSystem = "High-Voltage Traction Pack & Isolation Monitoring (IMD)",
            affectedComponent = "HV Battery Contactor Box, AC Compressor Inverter, CCS2 Charge Port",
            symptoms = listOf(
                "Red HV Isolation Hazard icon on cluster — READY mode blocked",
                "Main HV positive/negative contactors refuse to close after pre-charge",
                "Fault appears after deep water wading or monsoon pressure wash"
            ),
            possibleCauses = listOf(
                "Moisture ingress inside orange HV AC compressor or PTC heater plug",
                "Coolant seepage inside HV battery pack cooling plate",
                "Chafed orange HV cable shielding rubbing subframe"
            ),
            diagnosticChecks = listOf(
                DiagnosticCheckStep(
                    step = 1,
                    title = "HV Zero-Potential Lockout & Megohmmeter Isolation Test",
                    procedure = "Pull Manual Service Disconnect (MSD), wait 10 minutes, verify 0V DC, then test HV+ and HV- to chassis at 500V DC.",
                    toolRequired = "Fluke 1587 Insulation Multimeter + Class 0 1000V Gloves",
                    expectedReading = "> 200 MOhm healthy; fault triggers below 200 kOhm"
                ),
                DiagnosticCheckStep(
                    step = 2,
                    title = "Branch Isolation Elimination",
                    procedure = "Sequentially unplug HV PTC heater, HV AC compressor, and OBC while observing insulation resistance recovery.",
                    toolRequired = "Insulated EV Tool Kit",
                    expectedReading = "Resistance jumps > 50 MOhm when leaky branch is unplugged"
                )
            ),
            correctiveActions = listOf(
                "Dry and replace degraded IP67 silicone seals on HV orange interlock connectors.",
                "Replace shorted HV PTC heater or AC compressor assembly if internal winding leaks to housing.",
                "Verify IMD sensor CAN status and clear latched BMS isolation counter."
            ),
            safetyWarnings = listOf(
                "LETHAL VOLTAGE (320V-800V DC): Wear certified Class 0 1000V insulated gloves and pull MSD plug before touching orange cables."
            ),
            recommendedOemPart = "Bender-A-ISOM HV Isolation Monitor / HV Contactor TE-EV200",
            youtubeId = "BiVTr5WWE6s",
            videoTitle = "EV High Voltage Isolation Fault P0AA6 Step-by-Step Testing"
        ),
        DtcRecord(
            id = "EV-P0562",
            code = "P0562",
            domain = "EV",
            systemType = "ELECTRICAL",
            categoryChar = "P",
            manufacturer = "Tata Motors EV, Tesla, Hyundai E-GMP",
            compatibleModels = listOf("Tata Nexon EV", "Tesla Model 3/Y", "Hyundai Ioniq 5"),
            faultDescription = "12V Auxiliary Low-Voltage Bus Under-Voltage (< 11.2V)",
            hindiSummary = "गाड़ी की 12V ऑक्सिलरी बैटरी का वोल्टेज कम है या DC-DC कन्वर्टर उसे चार्ज नहीं कर रहा है।",
            severity = "HIGH",
            affectedSystem = "12V Auxiliary Power & HV DC-DC Converter",
            affectedComponent = "12V AGM Battery, DC-DC Buck Converter, Chassis Ground G102",
            symptoms = listOf(
                "12V Battery Low warning — HV contactors fail to close",
                "Power steering assist reduced and infotainment rebooting"
            ),
            possibleCauses = listOf(
                "Sulfated 12V auxiliary battery failing load test",
                "DC-DC converter 12V output fuse open",
                "High resistance at chassis ground stud (> 0.5 Ohm)"
            ),
            diagnosticChecks = listOf(
                DiagnosticCheckStep(
                    step = 1,
                    title = "DC-DC Active Charging Output Check",
                    procedure = "Measure voltage at 12V battery posts in READY state with headlights + blower ON.",
                    toolRequired = "CAT III Digital Multimeter",
                    expectedReading = "13.8V to 14.4V steady"
                )
            ),
            correctiveActions = listOf(
                "Replace weak 12V 45Ah AGM battery and clean ground terminal lug.",
                "Verify DC-DC converter output fuse and clear VCU/BMS low-voltage codes."
            ),
            safetyWarnings = listOf(
                "Never jump-start an EV from another vehicle's alternator without isolating sensitive VCU rails."
            ),
            recommendedOemPart = "EV-AGM-45AH Auxiliary Battery",
            youtubeId = "xiRO6lyw9m0",
            videoTitle = "Automotive Electrical Charging & 12V Bus Diagnostics"
        ),
        DtcRecord(
            id = "CAR-P0300",
            code = "P0300",
            domain = "CAR",
            systemType = "MECHANICAL",
            categoryChar = "P",
            manufacturer = "Maruti Suzuki, Hyundai, Mahindra, Toyota",
            compatibleModels = listOf("Maruti Swift 1.2 DualJet", "Hyundai Creta", "Mahindra XUV700", "Toyota Hilux"),
            faultDescription = "Random / Multiple Cylinder Misfire Detected",
            hindiSummary = "इंजन के एक से अधिक सिलेंडरों में मिसफायर हो रहा है — स्पार्क प्लग, इग्निशन कॉइल या फ्यूल इंजेक्टर की जांच करें।",
            severity = "HIGH",
            affectedSystem = "Ignition, Fuel Injection & Cylinder Compression",
            affectedComponent = "Spark Plugs / Ignition Coils / Common Rail Injectors",
            symptoms = listOf(
                "Flashing Check Engine MIL lamp under acceleration",
                "Rough engine vibration at idle and hesitation uphill",
                "Unburned fuel smell from exhaust tailpipe"
            ),
            possibleCauses = listOf(
                "Fouled spark plugs or weak ignition coil boots",
                "Unbalanced fuel rail pressure or clogged injector nozzles",
                "Intake manifold vacuum leak at PCV hose or gasket"
            ),
            diagnosticChecks = listOf(
                DiagnosticCheckStep(
                    step = 1,
                    title = "Live Mode $06 Cylinder Misfire Counter & Fuel Rail Test",
                    procedure = "Monitor individual cylinder misfire counts on OBD-II scanner and measure rail pressure.",
                    toolRequired = "OBD-II Scanner & Fuel Pressure Gauge",
                    expectedReading = "Zero misfire counts; Petrol rail 3.5 Bar / CRDi idle 280 Bar"
                )
            ),
            correctiveActions = listOf(
                "Replace worn iridium spark plugs (torque to 22-25 Nm) and cracked coil boots.",
                "Ultrasonic clean or replace faulty injector (Bosch OEM 0445110273 / 0445110369)."
            ),
            safetyWarnings = listOf(
                "Do not drive continuously with a flashing MIL — raw fuel melts the catalytic converter substrate."
            ),
            recommendedOemPart = "Bosch Piezo Injector 0445110273 / NGK Iridium Plugs",
            youtubeId = "vf-LzP-hYQw",
            videoTitle = "Injector Replacement & Backleak Testing on BS4/BS6 Engines"
        ),
        DtcRecord(
            id = "CAR-P0299",
            code = "P0299",
            domain = "CAR",
            systemType = "MECHANICAL",
            categoryChar = "P",
            manufacturer = "Mahindra, Tata, Hyundai, Ford, Toyota",
            compatibleModels = listOf("Mahindra Scorpio-N 2.2 mHawk", "Mahindra Thar", "Hyundai Creta 1.5 CRDi", "Toyota Innova Crysta"),
            faultDescription = "Turbocharger / Supercharger 'A' Underboost Condition",
            hindiSummary = "टर्बोचार्जर अपेक्षित बूस्ट प्रेशर नहीं बना पा रहा है — इंटरकूलर होज़ लीक, VGT एक्चुएटर या वैक्यूम पाइप जांचें।",
            severity = "MEDIUM",
            affectedSystem = "Forced Induction & Intercooler Charge Air",
            affectedComponent = "VGT Turbocharger Vanes, Intercooler Silicone Hose, MAP Sensor",
            symptoms = listOf(
                "Limp-home mode at 2500 RPM during highway overtaking",
                "Audible air whooshing hiss from engine bay under boost",
                "Low power climbing inclines with black exhaust haze"
            ),
            possibleCauses = listOf(
                "Split intercooler boost hose or loose T-bolt clamp",
                "Sticking Variable Geometry Turbo (VGT) unison ring vanes",
                "Ruptured vacuum modulator diaphragm or clogged soot MAP port"
            ),
            diagnosticChecks = listOf(
                DiagnosticCheckStep(
                    step = 1,
                    title = "Pressurized Charge-Air Smoke Leak Test",
                    procedure = "Cap turbo inlet and pressurize charge pipes to 1.2 Bar with regulated shop air + smoke.",
                    toolRequired = "Automotive Smoke Tester & Boost Adapter",
                    expectedReading = "Holds 1.2 Bar pressure for 60s with zero escaping smoke"
                ),
                DiagnosticCheckStep(
                    step = 2,
                    title = "VGT Actuator Stroke Sweep",
                    procedure = "Command VGT actuator 0% to 100% via diagnostic tool and watch linkage travel.",
                    toolRequired = "Bi-Directional Scan Tool / Hand Vacuum Pump",
                    expectedReading = "Smooth 12-14 mm full travel without mechanical sticking"
                )
            ),
            correctiveActions = listOf(
                "Replace split silicone intercooler hose and torque stainless T-bolt clamps.",
                "Decarbonize sticking VGT nozzle ring or replace E-VGT position actuator.",
                "Clean soot-blocked MAP sensor port on intake plenum."
            ),
            safetyWarnings = listOf(
                "Allow turbocharger bearing housing to cool before touching turbine side."
            ),
            recommendedOemPart = "Garrett VGT Cartridge / Silicone Boost Hose Kit",
            youtubeId = "QWlLYj2In6Q",
            videoTitle = "Automotive Turbo & Hydraulic Module Teardown"
        ),
        DtcRecord(
            id = "CAR-P0171",
            code = "P0171",
            domain = "CAR",
            systemType = "ELECTRICAL",
            categoryChar = "P",
            manufacturer = "Generic OBD-II (Maruti, Honda, Hyundai, VW)",
            compatibleModels = listOf("Maruti Baleno / Swift", "Honda City i-VTEC", "Hyundai i20", "VW Virtus"),
            faultDescription = "System Too Lean (Bank 1) — Long Term Fuel Trim > +25%",
            hindiSummary = "इंजन में हवा ज्यादा और फ्यूल कम जा रहा है (System Too Lean) — MAF सेंसर गंदगी या वैक्यूम लीक चेक करें।",
            severity = "MEDIUM",
            affectedSystem = "Air Metering & Closed-Loop Fuel Trim",
            affectedComponent = "MAF Sensor, Intake Boot, Upstream O2 / AFR Sensor, Fuel Pump",
            symptoms = listOf(
                "Surging idle RPM between 650 and 1100 RPM",
                "Hesitation when pressing accelerator from standstill",
                "LTFT + STFT exceeding +25% at idle"
            ),
            possibleCauses = listOf(
                "Dust-coated Mass Air Flow (MAF) hot-wire element",
                "Unmetered air entering cracked intake boot or brake booster hose",
                "Weak in-tank fuel pump pressure (< 2.8 Bar)"
            ),
            diagnosticChecks = listOf(
                DiagnosticCheckStep(
                    step = 1,
                    title = "Idle vs 2500 RPM Fuel Trim & MAF Check",
                    procedure = "Log STFT/LTFT and MAF g/s at warm idle, then hold 2500 RPM.",
                    toolRequired = "OBD-II Live Data Scanner",
                    expectedReading = "If trims normalize at 2500 RPM -> Vacuum leak; if still high -> Weak fuel delivery/MAF"
                )
            ),
            correctiveActions = listOf(
                "Spray MAF sensor element strictly with residue-free MAF cleaner (never touch wire).",
                "Replace torn PCV breather valve or cracked rubber air intake accordion hose."
            ),
            safetyWarnings = listOf(
                "Keep flammable aerosols away from hot exhaust manifolds."
            ),
            recommendedOemPart = "Bosch / Denso MAF Sensor Assembly",
            youtubeId = "7Trry5Q5D0Q",
            videoTitle = "Complete Breakdown of MAF, MAP & O2 Engine Sensors"
        ),
        DtcRecord(
            id = "COM-SPN3251",
            code = "SPN-3251",
            domain = "COMMERCIAL",
            systemType = "ELECTRICAL",
            categoryChar = "U",
            manufacturer = "SAE J1939 (Tata Prima, BharatBenz, JCB Stage V)",
            compatibleModels = listOf("Tata Signa / Prima BS6", "Ashok Leyland AVTR", "BharatBenz 2823R", "JCB 3CX Stage V"),
            faultDescription = "DPF Differential Pressure Above Normal — Soot Load Critical (FMI 0)",
            hindiSummary = "डीज़ल पार्टिकुलेट फिल्टर (DPF) में कालिख (Soot) भर गई है या डिफरेंशियल प्रेशर सेंसर की पाइप ब्लॉक है।",
            severity = "HIGH",
            affectedSystem = "BS6 / Stage V Exhaust Aftertreatment (DOC + DPF)",
            affectedComponent = "DPF Ceramic Substrate & Delta-P Sensor Impulse Tubes",
            symptoms = listOf(
                "Blinking DPF regeneration lamp & torque derate to 60%",
                "High exhaust backpressure > 180 mbar under load"
            ),
            possibleCauses = listOf(
                "Repeated aborted parked regenerations in short-haul city duty",
                "Carbon-plugged steel impulse sense lines to Delta-P sensor",
                "Failed 7th-injector Hydrocarbon (HC) doser valve"
            ),
            diagnosticChecks = listOf(
                DiagnosticCheckStep(
                    step = 1,
                    title = "Delta-P Sensor Zero Offset & Tube Purge",
                    procedure = "Check DPF differential pressure key-ON engine-OFF; clear steel sense pipes.",
                    toolRequired = "J1939 Diagnostic Tool",
                    expectedReading = "0.0 kPa (± 0.4 kPa) with engine OFF; < 3.5 kPa at clean idle"
                )
            ),
            correctiveActions = listOf(
                "Clear carbon from upstream/downstream DPF impulse hoses and replace cracked silicone couplers.",
                "Execute stationary service DPF regeneration outdoors on concrete pad and change diluted engine oil."
            ),
            safetyWarnings = listOf(
                "FIRE HAZARD: Exhaust tailpipe exceeds 600°C during stationary DPF regeneration — park 5m clear of dry grass or fuel."
            ),
            recommendedOemPart = "Bosch DPF Differential Pressure Sensor 0281006282",
            youtubeId = "Ei6Ug_TBJCk",
            videoTitle = "Stage V / BS6 DPF Regeneration & Sensor Pinout Guide"
        )
    )

    val verifiedDtcRecords: List<DtcRecord> by lazy {
        baseVerifiedRecords + JcbStage5DtcCatalog.records + ElectricVehicleDtcCatalog.allEvDtcs
    }
}
