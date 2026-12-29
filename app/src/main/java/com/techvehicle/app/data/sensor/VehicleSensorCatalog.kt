package com.techvehicle.app.data.sensor

import com.techvehicle.app.R

data class SensorCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconRes: Int,
    val accentColorHex: Long,
    val count: Int
)

data class SensorPinoutRow(
    val pinNumber: String,
    val pinFunction: String,
    val powerSupply: String,
    val ground: String,
    val signal: String,
    val wireColour: String,
    val testingMethod: String
)

data class SensorDtcMapping(
    val code: String,
    val description: String,
    val classification: String,
    val faultMeaning: String,
    val possibleCauses: List<String>,
    val commonSymptoms: List<String>,
    val relatedWiringCircuits: List<String>,
    val multimeterChecks: String,
    val scannerLiveDataChecks: String,
    val repairRecommendations: String,
    val verificationAfterRepair: String
)

data class SensorTechnicalSpec(
    val operatingPrinciple: String,
    val sensorType: String,
    val supplyVoltage: String,
    val referenceVoltage: String,
    val signalOutput: String,
    val resistance: String,
    val frequency: String,
    val operatingTemperature: String,
    val range: String,
    val connectorDetails: String
)

data class VehicleSensorItem(
    val id: String,
    val categoryId: String,
    val name: String,
    val shortName: String,
    val categoryTitle: String,
    val sensorType: String,
    val application: String,
    val vehicleSystem: String,
    val whatIsItHi: String,
    val whatIsItEn: String,
    val whyUsed: List<String>,
    val howItWorks: List<String>,
    val sensorLocation: String,
    val internalConstruction: List<String>,
    val technicalSpecs: SensorTechnicalSpec,
    val pinouts: List<SensorPinoutRow>,
    val workingSignalInput: String,
    val workingSignalOutput: String,
    val signalType: String, // Analog / Digital / PWM / Frequency / CAN
    val normalBehavior: String,
    val abnormalBehavior: String,
    val dtcMappings: List<SensorDtcMapping>,
    val failureSymptoms: List<String>,
    val rootCauses: List<String>,
    val testingProcedures: List<String>,
    val troubleshootingSteps: List<String>,
    val repairAndReplacement: List<String>,
    val vehicleApplications: List<String>,
    val technicalReferences: List<String>
)

object VehicleSensorCatalog {

    val categories = listOf(
        SensorCategory("ENGINE", "Engine Management Sensors", "CKP, CMP, MAP, MAF, TPS & Combustion", R.drawable.ic_3d_engine_scan, 0xFF3B82F6, 18),
        SensorCategory("FUEL", "Fuel System Sensors", "Rail Pressure, Low Pressure & Fuel Temp", R.drawable.ic_3d_fleet_spend, 0xFFF59E0B, 8),
        SensorCategory("AIR", "Air Intake & Turbocharger Sensors", "Boost, Vane Position & Intake Temp", R.drawable.ic_3d_schematics, 0xFF10B981, 7),
        SensorCategory("EXHAUST", "Exhaust & Emission Sensors", "O2, Wideband AFR, NOx & EGT", R.drawable.ic_3d_diagnostics, 0xFF8B5CF6, 8),
        SensorCategory("DPF", "DPF & SCR Sensors", "Differential Pressure, PM & AdBlue Quality", R.drawable.ic_3d_shield_verified, 0xFFEC4899, 9),
        SensorCategory("TRANSMISSION", "Transmission Sensors", "Input/Output Speed, Gear Position & Temp", R.drawable.ic_3d_car_obd, 0xFF6366F1, 6),
        SensorCategory("CHASSIS", "ABS & Chassis Sensors", "Wheel Speed, Yaw Rate, IMU & TPMS", R.drawable.ic_3d_car_service, 0xFF06B6D4, 9),
        SensorCategory("ADAS", "ADAS Sensors", "Radar, LiDAR, Cameras & Ultrasonic", R.drawable.ic_3d_masterclasses, 0xFF3B82F6, 9),
        SensorCategory("EV", "EV & Battery Management Sensors", "Cell Voltage, Pack Current & Isolation", R.drawable.ic_3d_symptom_wizard, 0xFF10B981, 10),
        SensorCategory("MOTOR", "Electric Motor & Inverter Sensors", "Resolver, Stator Temp & Inverter Feedback", R.drawable.ic_3d_field_techs, 0xFFF59E0B, 6),
        SensorCategory("HVAC", "HVAC Sensors", "Cabin Temp, Evaporator & Sunload", R.drawable.ic_3d_doc_locker, 0xFF06B6D4, 6),
        SensorCategory("BODY", "Body & Safety Sensors", "Seat Occupancy, Crash, Door & Hood", R.drawable.ic_3d_nav_home, 0xFFEF4444, 7),
        SensorCategory("NAVIGATION", "Navigation & Telematics Sensors", "GPS, Gyro & Cellular Telematics", R.drawable.ic_3d_nav_diagnose, 0xFF8B5CF6, 4),
        SensorCategory("HEAVY", "JCB & Heavy Equipment Sensors", "Hydraulic Pressure, Boom & Bucket", R.drawable.ic_3d_jcb_service, 0xFFF59E0B, 8),
        SensorCategory("HYDRAULIC", "Hydraulic Sensors", "Flow, Pressure & Viscosity Transducers", R.drawable.ic_3d_cat_truck, 0xFF10B981, 6),
        SensorCategory("ECU", "ECU & Electronic Monitoring", "Internal Microcontrollers & Watchdog", R.drawable.ic_3d_shield_verified, 0xFF64748B, 5)
    )

    val sensors = listOf(
        // 1. CKP
        VehicleSensorItem(
            id = "CKP",
            categoryId = "ENGINE",
            name = "Crankshaft Position Sensor",
            shortName = "CKP",
            categoryTitle = "Engine Management Sensors",
            sensorType = "Magnetic / Hall Effect",
            application = "Engine RPM & Top Dead Center (TDC) Synchronization",
            vehicleSystem = "Electronic Fuel Injection (EFI) / CRDi",
            whatIsItHi = "क्रैंकशाफ्ट पोजीशन सेंसर (CKP) इंजन के घूमने की गति और पिस्टन की स्थिति (TDC) को मापता है ताकि ECU सही समय पर फ्यूल इंजेक्शन और स्पार्क दे सके।",
            whatIsItEn = "The Crankshaft Position Sensor (CKP) monitors crankshaft rotational speed and piston position (TDC) for precise fuel injection and ignition timing synchronization.",
            whyUsed = listOf(
                "Essential for calculating engine RPM and crankshaft angle.",
                "Enables sequential fuel injection and ignition timing.",
                "Without CKP signal, the ECU cuts fuel injectors and ignition spark, preventing engine start."
            ),
            howItWorks = listOf(
                "Hall Effect or Inductive sensor placed near the tone wheel (crankshaft target wheel with missing teeth).",
                "As teeth pass the magnetic core, AC voltage pulses or square wave digital pulses are generated.",
                "The missing tooth creates a unique synchronization gap recognized by the ECU as TDC for cylinder #1."
            ),
            sensorLocation = "Mounted on the engine block near the flywheel ring gear or crankshaft harmonic balancer pulley.",
            internalConstruction = listOf(
                "Permanent magnet core with copper induction winding (inductive) or Hall integrated circuit (active).",
                "Shielded dual-conductor wiring to protect against electromagnetic interference (EMI)."
            ),
            technicalSpecs = SensorTechnicalSpec(
                operatingPrinciple = "Inductive / Hall Effect",
                sensorType = "3-Wire Active Digital or 2-Wire Inductive",
                supplyVoltage = "5V / 12V (Hall Type)",
                referenceVoltage = "VCC 5V from ECU",
                signalOutput = "Square wave 0-5V pulse train (Hall) or 0.5V - 10V AC (Inductive)",
                resistance = "500 - 1200 Ohms (Inductive Type)",
                frequency = "Proportional to Engine RPM (e.g., 3000 RPM = ~100 Hz)",
                operatingTemperature = "-40°C to +150°C",
                range = "0 to 10,000+ RPM",
                connectorDetails = "Weather-pack 3-pin waterproof connector"
            ),
            pinouts = listOf(
                SensorPinoutRow("Pin 1", "Sensor Supply Voltage", "+5V from ECU", "-", "-", "Red / Yellow", "Measure voltage with ignition ON (~5V)"),
                SensorPinoutRow("Pin 2", "Signal Output", "-", "-", "Square wave RPM pulses", "Blue / Black", "Check with oscilloscope or multimeter frequency mode"),
                SensorPinoutRow("Pin 3", "Signal Ground / Shield", "-", "Chassis Ground", "-", "Black / Brown", "Continuity check to ECU ground (< 0.2 Ohms)")
            ),
            workingSignalInput = "Magnetic flux variations from crankshaft reluctor wheel teeth",
            workingSignalOutput = "Digital square wave pulses synchronized with crankshaft rotation",
            signalType = "Digital Pulse Train (Square Wave)",
            normalBehavior = "Clean, uniform square wave pulses with distinct missing tooth gap every rotation.",
            abnormalBehavior = "Signal dropouts, erratic waveform amplitude, noise spikes, or complete signal loss.",
            dtcMappings = listOf(
                SensorDtcMapping(
                    code = "P0335",
                    description = "Crankshaft Position Sensor A Circuit Malfunctioning",
                    classification = "Powertrain (Generic)",
                    faultMeaning = "ECU detected no signal pulses from CKP sensor during cranking.",
                    possibleCauses = listOf("Faulty CKP sensor internal winding", "Loose sensor mounting bolt", "Damaged reluctor wheel teeth", "Wiring harness short or open circuit"),
                    commonSymptoms = listOf("Engine cranks but refuses to start", "Sudden engine stalling while driving", "Intermittent misfires and harsh hesitation"),
                    relatedWiringCircuits = listOf("ECU Pin 32 to CKP Signal", "Engine ground circuit"),
                    multimeterChecks = "Check AC voltage during cranking (> 0.5V AC) or DC square wave (0-5V).",
                    scannerLiveDataChecks = "Engine Speed (RPM) reads 0 RPM during cranking even though engine is turning.",
                    repairRecommendations = "Clean sensor tip, check air gap (0.5 - 1.2 mm), inspect wiring harness, replace sensor if internal open circuit.",
                    verificationAfterRepair = "Clear DTC codes, verify RPM reads correctly during cranking, test drive."
                ),
                SensorDtcMapping(
                    code = "P0336",
                    description = "Crankshaft Position Sensor A Range / Performance",
                    classification = "Powertrain (Generic)",
                    faultMeaning = "CKP signal pattern deviates from expected synchronization profile.",
                    possibleCauses = listOf("Excessive air gap", "Debris on sensor magnetic tip", "Worn crankshaft thrust bearing causing axial play"),
                    commonSymptoms = listOf("Long crank time before starting", "Rough idle and erratic tachometer reading"),
                    relatedWiringCircuits = listOf("Shielded signal wire grounding"),
                    multimeterChecks = "Check resistance and waveform continuity with oscilloscope.",
                    scannerLiveDataChecks = "Verify erratic RPM spikes or sync loss counters.",
                    repairRecommendations = "Remove sensor, clean iron debris from tip, inspect tone wheel for bent teeth.",
                    verificationAfterRepair = "Verify stable RPM sync on OBD scanner live data."
                )
            ),
            failureSymptoms = listOf("Engine no-start condition", "Engine stalling after warming up", "Extended cranking time", "Tachometer drops to zero while driving"),
            rootCauses = listOf("Thermal fatigue of internal semiconductor chip", "Metal debris accumulation on magnetic tip", "Wiring chafing against exhaust manifold"),
            testingProcedures = listOf(
                "Visual Inspection: Check for secure mounting and wire harness integrity.",
                "Multimeter Test: Measure resistance (inductive) or supply voltage (Hall).",
                "Oscilloscope Test: Connect probe to signal and ground during cranking to verify square wave."
            ),
            troubleshootingSteps = listOf(
                "1. Verify battery voltage and starter motor cranking speed.",
                "2. Check for active DTC P0335, P0336, P0337.",
                "3. Inspect CKP connector for corrosion or oil contamination.",
                "4. Test sensor signal output using oscilloscope."
            ),
            repairAndReplacement = listOf(
                "Disconnect negative battery terminal.",
                "Remove single retaining bolt securing CKP sensor.",
                "Pull sensor straight out, clean mounting bore.",
                "Install new O-ring lubricated with clean engine oil, torque bolt to specification (9-12 Nm)."
            ),
            vehicleApplications = listOf("JCB 3DX EcoMAX Diesel", "Tata Nexon / Safari 2.0L Kryotec", "Maruti Suzuki 1.3L / 1.5L DDiS/Petrol", "Hyundai Creta 1.5 CRDi"),
            technicalReferences = listOf("OEM Workshop Manual - Powertrain Section 6A", "SAE J1939 / OBD-II Diagnostic Handbook", "Bosch Electronic Engine Management Guide p. 114")
        ),

        // 2. MAP
        VehicleSensorItem(
            id = "MAP",
            categoryId = "ENGINE",
            name = "Manifold Absolute Pressure Sensor",
            shortName = "MAP",
            categoryTitle = "Engine Management Sensors",
            sensorType = "Piezoresistive Silicon / Capacitive",
            application = "Intake Manifold Vacuum & Boost Pressure Measurement",
            vehicleSystem = "Electronic Fuel Injection & Turbo Control",
            whatIsItHi = "मैनिफोल्ड एब्सोल्यूट प्रेशर (MAP) सेंसर इनटेक मैनिफोल्ड के दबाव को मापता है जिससे इंजन लोड की गणना होती है।",
            whatIsItEn = "The Manifold Absolute Pressure (MAP) sensor measures absolute pressure inside the intake manifold, providing essential engine load data to the ECU.",
            whyUsed = listOf(
                "Calculates air mass flow and engine load for fuel injection timing.",
                "Controls turbocharger boost pressure regulation in turbocharged diesel and petrol engines."
            ),
            howItWorks = listOf(
                "Contains a silicon diaphragm with piezoresistive strain gauges exposed to manifold vacuum.",
                "Pressure changes deflect the diaphragm, altering electrical resistance and output voltage."
            ),
            sensorLocation = "Mounted directly on the intake manifold plenum or connected via vacuum hose.",
            internalConstruction = listOf(
                "Silicon pressure sensing chip with integrated signal conditioning ASIC.",
                "Epoxy-sealed housing with O-ring vacuum seal."
            ),
            technicalSpecs = SensorTechnicalSpec(
                operatingPrinciple = "Piezoresistive Silicon Strain Gauge",
                sensorType = "3-Wire Analog Voltage Output",
                supplyVoltage = "5.0V ± 0.1V",
                referenceVoltage = "5V from ECU",
                signalOutput = "0.2V (high vacuum) to 4.8V (atmospheric/boost)",
                resistance = "Internal bridge circuit",
                frequency = "Analog DC voltage",
                operatingTemperature = "-40°C to +125°C",
                range = "20 kPa to 250 kPa (or up to 400 kPa in turbo engines)",
                connectorDetails = "3-way sealed connector"
            ),
            pinouts = listOf(
                SensorPinoutRow("Pin 1", "Ground", "-", "ECU Sensor Ground", "-", "Black / White", "Continuity to ECU ground (< 0.2 Ohms)"),
                SensorPinoutRow("Pin 2", "Signal Output", "-", "-", "0.5V - 4.5V DC", "Green / Yellow", "Voltage changes with vacuum application"),
                SensorPinoutRow("Pin 3", "Reference Power", "+5V from ECU", "-", "-", "Brown / Red", "Steady 5.0V with ignition ON")
            ),
            workingSignalInput = "Intake manifold absolute pressure / vacuum",
            workingSignalOutput = "Proportional analog DC voltage (0.5V - 4.5V)",
            signalType = "Analog DC Voltage",
            normalBehavior = "~1.2V at idle (high vacuum), ~4.0V at wide open throttle (atmospheric).",
            abnormalBehavior = "Stuck voltage (no response to throttle), voltage pegged at 0V or 5V.",
            dtcMappings = listOf(
                SensorDtcMapping(
                    code = "P0107",
                    description = "Manifold Absolute Pressure / Barometric Pressure Circuit Low Input",
                    classification = "Powertrain (Generic)",
                    faultMeaning = "MAP sensor signal voltage dropped below normal operating threshold (~0.1V).",
                    possibleCauses = listOf("Short to ground in signal wire", "Faulty MAP sensor", "ECU internal failure"),
                    commonSymptoms = listOf("Engine lacks power", "Black smoke from exhaust", "Rich air-fuel mixture DTCs"),
                    relatedWiringCircuits = listOf("MAP Signal wire to ECU Pin 14"),
                    multimeterChecks = "Measure signal wire voltage at key ON (should be > 0.3V).",
                    scannerLiveDataChecks = "MAP pressure reads absolute zero or constant low value.",
                    repairRecommendations = "Check for pinched wiring, replace MAP sensor if internal short exists.",
                    verificationAfterRepair = "Clear codes and monitor live MAP pressure matching barometric pressure at key ON."
                )
            ),
            failureSymptoms = listOf("Rough idle and stalling", "Poor acceleration and sluggish response", "Engine running rich or lean"),
            rootCauses = listOf("Carbon buildup clogging pressure inlet port", "Moisture or oil droplets entering sensor housing"),
            testingProcedures = listOf("Apply hand vacuum pump while monitoring signal voltage with multimeter.", "Verify 5V reference supply and ground integrity."),
            troubleshootingSteps = listOf("1. Inspect vacuum port for soot clogging.", "2. Check 5V VCC and ground.", "3. Verify signal voltage response with vacuum gauge."),
            repairAndReplacement = listOf("Unplug electrical connector, remove T20 Torx retaining screw, pull out sensor, replace O-ring."),
            vehicleApplications = listOf("JCB EcoMAX Stage V", "Tata Kryotec 2.0L", "Hyundai 1.5L CRDi"),
            technicalReferences = listOf("Bosch EMS Manual Section 4", "OEM Diagnostic Standard")
        ),

        // 3. O2 Sensor
        VehicleSensorItem(
            id = "O2",
            categoryId = "EXHAUST",
            name = "Oxygen Sensor (Lambda Sensor)",
            shortName = "O2 / Lambda",
            categoryTitle = "Exhaust & Emission Sensors",
            sensorType = "Zirconia Dioxide / Planar",
            application = "Exhaust Gas Oxygen Concentration & Air-Fuel Ratio Control",
            vehicleSystem = "Emission Control & Closed Loop Fuel Trim",
            whatIsItHi = "ऑक्सीजन सेंसर (O2 Sensor) निकास गैसों में ऑक्सीजन की मात्रा को मापकर हवा-ईंधन अनुपात (AFR) को नियंत्रित करता है।",
            whatIsItEn = "The Oxygen (O2) sensor measures residual oxygen in exhaust gases, allowing the ECU to maintain stoichiometric air-fuel ratio (14.7:1).",
            whyUsed = listOf(
                "Enables closed-loop fuel injection control for optimal emissions and fuel economy.",
                "Monitors catalytic converter efficiency."
            ),
            howItWorks = listOf(
                "Zirconia ceramic element generates a galvanic voltage (0.1V lean to 0.9V rich) when exhaust oxygen differs from ambient air."
            ),
            sensorLocation = "Threaded into exhaust manifold upstream and downstream of the catalytic converter.",
            internalConstruction = listOf(
                "Zirconia ceramic bulb coated with porous platinum electrodes, internal ceramic heating element."
            ),
            technicalSpecs = SensorTechnicalSpec(
                operatingPrinciple = "Zirconia Electrochemical Galvanic Cell",
                sensorType = "4-Wire Heated O2 Sensor (HO2S)",
                supplyVoltage = "12V (Heater Circuit)",
                referenceVoltage = "0.45V Bias from ECU",
                signalOutput = "0.1V (Lean) to 0.9V (Rich)",
                resistance = "3 - 15 Ohms (Heater winding)",
                frequency = "1 - 3 Hz oscillation in closed loop",
                operatingTemperature = "Operating temp > 300°C",
                range = "Lambda 0.7 to 1.6",
                connectorDetails = "4-pin high temperature connector"
            ),
            pinouts = listOf(
                SensorPinoutRow("Pin 1", "Heater Power (+)", "Battery 12V via Relay", "-", "-", "White", "12V with engine running"),
                SensorPinoutRow("Pin 2", "Heater Ground (-)", "-", "Engine Ground / ECU PWM", "-", "White", "Ground continuity"),
                SensorPinoutRow("Pin 3", "Sensor Ground", "-", "ECU Signal Ground", "-", "Grey", "Continuity to ECU"),
                SensorPinoutRow("Pin 4", "Sensor Signal Output", "-", "-", "0.1V - 0.9V DC", "Black", "Dynamic oscillation 0.1V - 0.9V")
            ),
            workingSignalInput = "Oxygen ion concentration gradient across zirconia element",
            workingSignalOutput = "0.1V to 0.9V DC analog voltage",
            signalType = "Analog Galvanic Voltage",
            normalBehavior = "Rapidly switching between 0.2V and 0.8V (~1 to 3 times per second) once operating temp is reached.",
            abnormalBehavior = "Lazy response time, flat-lined voltage (stuck rich or lean), heater circuit open.",
            dtcMappings = listOf(
                SensorDtcMapping(
                    code = "P0130",
                    description = "O2 Sensor Circuit Malfunction (Bank 1 Sensor 1)",
                    classification = "Powertrain (Generic)",
                    faultMeaning = "Upstream oxygen sensor signal is out of expected operating range.",
                    possibleCauses = listOf("Exhaust leak before sensor", "Contaminated sensor tip (silicone or oil)", "Faulty internal heater"),
                    commonSymptoms = listOf("High fuel consumption", "Engine hesitation", "Check Engine Light illuminated"),
                    relatedWiringCircuits = listOf("HO2S Signal and Heater circuits"),
                    multimeterChecks = "Measure DC voltage fluctuation between 0.1V and 0.9V.",
                    scannerLiveDataChecks = "Bank 1 Sensor 1 voltage should oscillate actively during warm idle.",
                    repairRecommendations = "Check for exhaust leaks upstream, replace HO2S sensor if poisoned.",
                    verificationAfterRepair = "Perform drive cycle and verify closed loop fuel trim operation."
                )
            ),
            failureSymptoms = listOf("Reduced fuel mileage", "Black exhaust smoke", "Failed emission test"),
            rootCauses = listOf("Fuel additive contamination (lead, silicone)", "Carbon fouling from oil burning"),
            testingProcedures = listOf("Monitor sensor voltage oscillation on live data scanner during warm engine idle."),
            troubleshootingSteps = listOf("1. Check heater circuit resistance (~5 ohms).", "2. Verify exhaust system is free of leaks.", "3. Inspect sensor tip for oil or coolant fouling."),
            repairAndReplacement = listOf("Allow exhaust to cool, use 22mm oxygen sensor socket, apply anti-seize to threads of new sensor, torque to 40 Nm."),
            vehicleApplications = listOf("All Petrol Cars & BS6/BS7 Gasoline Vehicles"),
            technicalReferences = listOf("Bosch Automotive Handbook - Emission Sensors", "ISO 15031-5 OBD Standards")
        ),

        // 4. Wheel Speed Sensor (ABS)
        VehicleSensorItem(
            id = "WSS",
            categoryId = "CHASSIS",
            name = "Wheel Speed Sensor",
            shortName = "WSS / ABS Sensor",
            categoryTitle = "ABS & Chassis Sensors",
            sensorType = "Active Hall Effect / Magnetoresistive",
            application = "Wheel Rotational Speed & Direction Detection",
            vehicleSystem = "Anti-lock Braking System (ABS) & Electronic Stability Program (ESP)",
            whatIsItHi = "व्हील स्पीड सेंसर प्रत्येक पहिए की घूमने की गति को मापकर ABS और ट्रैक्शन कंट्रोल सिस्टम को डेटा भेजता है।",
            whatIsItEn = "The Wheel Speed Sensor (WSS) monitors individual wheel rotational speed to prevent wheel lockup during emergency braking and wheel slip during acceleration.",
            whyUsed = listOf(
                "Vital for ABS, ESP, Traction Control, and Tire Pressure Monitoring (indirect TPMS).",
                "Detects impending wheel lockup and commands hydraulic modulator valve release."
            ),
            howItWorks = listOf(
                "Active Hall sensor detects magnetic north/south pole transitions of magnetic encoder ring sealed in wheel bearing."
            ),
            sensorLocation = "Mounted in the steering knuckle or axle housing adjacent to each wheel hub bearing.",
            internalConstruction = listOf(
                "Hall-effect integrated circuit with internal pulse current transmitter."
            ),
            technicalSpecs = SensorTechnicalSpec(
                operatingPrinciple = "Active Hall Effect / AMR",
                sensorType = "2-Wire Current Protocol (Pulse Width Modulated)",
                supplyVoltage = "12V / 9-16V system power",
                referenceVoltage = "Supplied by ABS Electronic Control Unit",
                signalOutput = "7mA (Low state) / 14mA (High state) pulsed current",
                resistance = "High resistance / active circuit",
                frequency = "Proportional to wheel speed (~0 - 3000 Hz)",
                operatingTemperature = "-40°C to +130°C",
                range = "0 to 300 km/h vehicle speed",
                connectorDetails = "Sealed 2-pin automotive connector"
            ),
            pinouts = listOf(
                SensorPinoutRow("Pin 1", "Sensor Power / Signal", "Supply from ABS Module", "-", "7mA / 14mA Current Pulses", "Yellow / Blue", "Current clamp / oscilloscope"),
                SensorPinoutRow("Pin 2", "Sensor Ground", "-", "ABS Module Return", "-", "Black / Brown", "Continuity to ABS module")
            ),
            workingSignalInput = "Magnetic encoder ring passing sensor tip",
            workingSignalOutput = "Pulsed current signal (7mA / 14mA square wave)",
            signalType = "Pulsed Current Digital",
            normalBehavior = "Clean square wave current pulses scaling proportionally with wheel speed.",
            abnormalBehavior = "Signal loss, erratic pulse count due to air gap corrosion or damaged tone ring.",
            dtcMappings = listOf(
                SensorDtcMapping(
                    code = "C0035",
                    description = "Left Front Wheel Speed Sensor Circuit Malfunction",
                    classification = "Chassis (ABS / ESP)",
                    faultMeaning = "ABS module detected open, short, or invalid signal from left front wheel sensor.",
                    possibleCauses = listOf("Damaged sensor wiring harness near suspension", "Iron filings on magnetic encoder ring", "Excessive wheel bearing play"),
                    commonSymptoms = listOf("ABS Warning light ON", "Traction control disabled", "ABS pulsing during normal braking"),
                    relatedWiringCircuits = listOf("ABS module to Front Left WSS harness"),
                    multimeterChecks = "Check for voltage supply from ABS module (~10-12V) and current draw.",
                    scannerLiveDataChecks = "Compare all 4 wheel speeds during road test; faulty wheel speed reads 0 or erratic.",
                    repairRecommendations = "Clean tone ring, repair chaffed wiring harness, replace WSS sensor if faulty.",
                    verificationAfterRepair = "Clear ABS fault codes and test drive above 20 km/h to confirm wheel speed parity."
                )
            ),
            failureSymptoms = listOf("ABS light illuminated on dashboard", "Loss of traction control", "Spongy or unusual brake pedal feedback"),
            rootCauses = listOf("Brake dust and metallic debris buildup", "Straining wiring harness during steering lock"),
            testingProcedures = listOf("Use OBD scanner live data to verify wheel speed readings during rolling test."),
            troubleshootingSteps = listOf("1. Inspect sensor head and tone ring for metallic debris.", "2. Check wiring continuity through suspension travel.", "3. Verify ABS module power and ground."),
            repairAndReplacement = listOf("Raise vehicle, remove wheel, unbolt sensor retaining screw, disconnect electrical plug, install new sensor."),
            vehicleApplications = listOf("All Modern Cars, SUVs, Commercial Trucks & JCB Machines with ABS"),
            technicalReferences = listOf("Bosch ABS/ESP Technical Manual", "ISO 26262 Functional Safety Standard")
        ),

        // 5. High Pressure Fuel Rail Pressure Sensor (Common Rail / CRDi)
        VehicleSensorItem(
            id = "FRP",
            categoryId = "FUEL",
            name = "Fuel Rail Pressure Sensor",
            shortName = "FRP Sensor",
            categoryTitle = "Fuel System Sensors",
            sensorType = "Piezoresistive Diaphragm",
            application = "Common Rail Diesel / Gasoline Direct Injection Pressure Monitoring",
            vehicleSystem = "CRDi / GDI Fuel Injection",
            whatIsItHi = "फ्यूल रेल प्रेशर (FRP) सेंसर कॉमन रेल में डीजल या पेट्रोल के अति उच्च दबाव (1500-2500 बार) को मापता है।",
            whatIsItEn = "The Fuel Rail Pressure (FRP) sensor monitors extremely high fuel pressures (up to 2500+ bar) inside the common rail for precise injection timing and quantity.",
            whyUsed = listOf(
                "Ensures accurate fuel injection quantity and atomization.",
                "Controls high-pressure fuel pump regulator valve."
            ),
            howItWorks = listOf(
                "High-pressure fuel acts on a steel diaphragm inside the sensor, changing piezoresistive bridge output voltage."
            ),
            sensorLocation = "Mounted directly on the high-pressure steel fuel rail distributor.",
            internalConstruction = listOf(
                "High-strength stainless steel body with internal micro-machined silicon pressure sensor element."
            ),
            technicalSpecs = SensorTechnicalSpec(
                operatingPrinciple = "Stainless Steel Piezoresistive",
                sensorType = "3-Wire Analog Sensor",
                supplyVoltage = "5.0V",
                referenceVoltage = "5V from ECU",
                signalOutput = "0.5V (0 bar) to 4.5V (2000+ bar)",
                resistance = "Bridge resistance",
                frequency = "Analog DC",
                operatingTemperature = "-40°C to +140°C",
                range = "0 to 2500 Bar",
                connectorDetails = "3-pin specialized high-pressure fuel system connector"
            ),
            pinouts = listOf(
                SensorPinoutRow("Pin 1", "Sensor Ground", "-", "ECU Ground", "-", "Black", "Continuity to ECU"),
                SensorPinoutRow("Pin 2", "Signal Output", "-", "-", "0.5V - 4.5V proportional to rail pressure", "White", "Voltage test with multimeter"),
                SensorPinoutRow("Pin 3", "Reference Voltage", "+5V from ECU", "-", "-", "Red", "5V steady with key ON")
            ),
            workingSignalInput = "High pressure fuel in common rail (0 - 2500 bar)",
            workingSignalOutput = "0.5V to 4.5V analog signal",
            signalType = "Analog DC Voltage",
            normalBehavior = "~1.0V to 1.5V at idle (~300 bar), ~3.5V to 4.2V under heavy acceleration.",
            abnormalBehavior = "Rail pressure too high/low DTCs, voltage flat-line.",
            dtcMappings = listOf(
                SensorDtcMapping(
                    code = "P0087",
                    description = "Fuel Rail / System Pressure - Too Low",
                    classification = "Powertrain (Common Rail Diesel / GDI)",
                    faultMeaning = "Actual fuel rail pressure is significantly lower than commanded ECU target pressure.",
                    possibleCauses = listOf("Worn high-pressure fuel pump", "Clogged fuel filter", "Faulty fuel pressure regulator valve", "Leaking fuel injector return"),
                    commonSymptoms = listOf("Engine cranking long without starting", "Limp home mode / Engine power loss", "Engine stalling under load"),
                    relatedWiringCircuits = listOf("FRP signal wire, IMV / SCV regulator valve circuits"),
                    multimeterChecks = "Check FRP signal voltage at key ON (~1.0V) and during cranking.",
                    scannerLiveDataChecks = "Compare 'Desired Rail Pressure' vs 'Actual Rail Pressure' on live data.",
                    repairRecommendations = "Replace clogged fuel filter, test fuel pump output, check injector leak-off rate.",
                    verificationAfterRepair = "Clear DTCs, perform rail pressure relief test and road test."
                )
            ),
            failureSymptoms = listOf("Engine start failure", "Reduced engine power (Limp mode)", "Engine surging"),
            rootCauses = listOf("Contaminated diesel fuel (water or particles)", "High mileage mechanical wear"),
            testingProcedures = listOf("Monitor rail pressure live data during cranking and acceleration."),
            troubleshootingSteps = listOf("1. Check fuel filter condition.", "2. Test injector return flow.", "3. Verify FRP sensor 5V supply and signal voltage."),
            repairAndReplacement = listOf("Depressurize high-pressure fuel system completely before loosening sensor. Replace high-pressure rail sensor and torque to 45 Nm."),
            vehicleApplications = listOf("JCB EcoMAX Stage V CRDi", "Tata 2.0L Kryotec Diesel", "Hyundai 1.5 CRDi", "Mahindra mHawk"),
            technicalReferences = listOf("Bosch Common Rail (CRS) Technical Specification", "ISO 27145 OBD Heavy Duty Standards")
        ),

        // 6. DPF Differential Pressure Sensor
        VehicleSensorItem(
            id = "DPF_DPS",
            categoryId = "DPF",
            name = "DPF Differential Pressure Sensor",
            shortName = "DPF DPS",
            categoryTitle = "DPF & SCR Sensors",
            sensorType = "Piezoresistive Differential Pressure",
            application = "Diesel Particulate Filter Soot Loading & Regeneration Trigger",
            vehicleSystem = "Aftertreatment / Emission Control",
            whatIsItHi = "डीपीएफ डिफरेंशियल प्रेशर सेंसर डीजल पार्टिक्युलेट फिल्टर (DPF) के आगे और पीछे के दबाव के अंतर को मापकर सोत जमा होने का पता लगाता है।",
            whatIsItEn = "The DPF Differential Pressure Sensor measures exhaust pressure before and after the Diesel Particulate Filter to determine soot accumulation and trigger automatic regeneration.",
            whyUsed = listOf(
                "Calculates soot load inside DPF to initiate active or passive regeneration cycles.",
                "Protects DPF from thermal overload and clogging."
            ),
            howItWorks = listOf(
                "Two metallic pipes connect upstream and downstream of DPF to internal piezoresistive sensor chambers.",
                "Pressure difference across soot cake generates proportional voltage signal."
            ),
            sensorLocation = "Mounted on the engine firewall or inner fender with silicone hoses connected to DPF inlet and outlet ports.",
            internalConstruction = listOf(
                "Dual port pressure sensor with integrated temperature compensation circuit."
            ),
            technicalSpecs = SensorTechnicalSpec(
                operatingPrinciple = "Piezoresistive Differential Pressure",
                sensorType = "3-Wire Analog / CAN Sensor",
                supplyVoltage = "5.0V",
                referenceVoltage = "5V from ECU",
                signalOutput = "0.5V (0 kPa) to 4.5V (100 kPa)",
                resistance = "Internal electronic circuit",
                frequency = "Analog DC voltage",
                operatingTemperature = "-40°C to +150°C",
                range = "0 to 100 kPa differential",
                connectorDetails = "3-pin waterproof connector with dual silicone pressure nipples"
            ),
            pinouts = listOf(
                SensorPinoutRow("Pin 1", "Sensor Supply", "+5V from ECU", "-", "-", "Red", "5V steady"),
                SensorPinoutRow("Pin 2", "Sensor Ground", "-", "ECU Ground", "-", "Black", "Continuity to ground"),
                SensorPinoutRow("Pin 3", "Signal Output", "-", "-", "0.5V - 4.5V", "Yellow", "Voltage increases with DPF clogging")
            ),
            workingSignalInput = "Pressure difference (Delta P) across Diesel Particulate Filter",
            workingSignalOutput = "0.5V to 4.5V DC proportional to pressure drop",
            signalType = "Analog DC Voltage",
            normalBehavior = "~0.5V at idle / clean DPF, rising up to 3.0V+ under high load or when DPF is soot-loaded.",
            abnormalBehavior = "Stuck voltage, erratic readings, hose disconnected or blocked.",
            dtcMappings = listOf(
                SensorDtcMapping(
                    code = "P2453",
                    description = "Diesel Particulate Filter Pressure Sensor A Circuit Range / Performance",
                    classification = "Powertrain (Diesel Emission)",
                    faultMeaning = "Differential pressure sensor signal is implausible relative to engine speed and load.",
                    possibleCauses = listOf("Blocked or melted silicone pressure tubes", "Water condensation freezing in tubes", "Faulty DPF differential pressure sensor"),
                    commonSymptoms = listOf("DPF Regeneration disabled", "Engine warning light ON", "Limp mode activation"),
                    relatedWiringCircuits = listOf("DPF sensor signal wire, 5V power supply"),
                    multimeterChecks = "Check supply voltage (5V) and signal voltage at idle.",
                    scannerLiveDataChecks = "DPF Delta Pressure should read ~0 to 10 kPa at idle and rise under acceleration.",
                    repairRecommendations = "Inspect and clear silicone hoses, check for melted lines, replace sensor if signal drifts.",
                    verificationAfterRepair = "Perform forced DPF regeneration and reset ash/soot learned values with diagnostic scanner."
                )
            ),
            failureSymptoms = listOf("Frequent DPF clogging", "Dashboard DPF warning light", "Engine power restriction"),
            rootCauses = listOf("Short city driving trips preventing passive regeneration", "Exhaust soot accumulation"),
            testingProcedures = listOf("Check pressure hoses for cracks, soot blockages, or pinching."),
            troubleshootingSteps = listOf("1. Inspect silicone pipes for leaks or melting.", "2. Check sensor electrical connector.", "3. Verify live data delta pressure."),
            repairAndReplacement = listOf("Disconnect battery, unplug electrical connector, remove pressure hoses carefully, replace sensor and secure hoses with spring clamps."),
            vehicleApplications = listOf("JCB Stage V Excavators & Backhoes", "Tata BS6 Heavy Trucks & Buses", "Mahindra & Ashok Leyland BS6 Diesels"),
            technicalReferences = listOf("Bosch Aftertreatment Systems Manual", "OBD-II Emission Standard ISO 15765")
        )
    )
}
