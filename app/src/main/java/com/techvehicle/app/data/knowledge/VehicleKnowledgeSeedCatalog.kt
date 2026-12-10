package com.techvehicle.app.data.knowledge

import com.techvehicle.app.data.catalog.WarningLightsCatalog

/**
 * Relational seed database for Indian & Commercial OEM Manufacturers, Models, Variants,
 * Systems, Bike/Truck/JCB/Car Warning Symbols, and Brand-Linked DTCs.
 */
object VehicleKnowledgeSeedCatalog {

    val brands: List<ManufacturerBrand> = listOf(
        ManufacturerBrand(
            id = "jcb_india",
            name = "JCB India",
            shortCode = "JCB",
            country = "India / UK",
            tagline = "EcoMAX Stage V & 3DX Backhoe Loaders",
            primaryColorHex = 0xFFEAB308,
            secondaryColorHex = 0xFF1E293B,
            categories = listOf(VehicleCategoryType.JCB),
            isIndianBrand = true
        ),
        ManufacturerBrand(
            id = "tata_motors",
            name = "Tata Motors",
            shortCode = "TATA",
            country = "India",
            tagline = "Passenger EV/ICE & Heavy Commercial Fleet",
            primaryColorHex = 0xFF1D4ED8,
            secondaryColorHex = 0xFF0F172A,
            categories = listOf(VehicleCategoryType.CAR, VehicleCategoryType.TRUCK),
            isIndianBrand = true
        ),
        ManufacturerBrand(
            id = "mahindra",
            name = "Mahindra",
            shortCode = "M&M",
            country = "India",
            tagline = "SUVs, Commercial Pick-Ups & EarthMaster Backhoes",
            primaryColorHex = 0xFFDC2626,
            secondaryColorHex = 0xFF1E293B,
            categories = listOf(VehicleCategoryType.CAR, VehicleCategoryType.TRUCK, VehicleCategoryType.JCB),
            isIndianBrand = true
        ),
        ManufacturerBrand(
            id = "maruti_suzuki",
            name = "Maruti Suzuki",
            shortCode = "MS",
            country = "India",
            tagline = "K-Series DualJet, Smart Hybrid & CNG Powertrains",
            primaryColorHex = 0xFF2563EB,
            secondaryColorHex = 0xFFDC2626,
            categories = listOf(VehicleCategoryType.CAR),
            isIndianBrand = true
        ),
        ManufacturerBrand(
            id = "ashok_leyland",
            name = "Ashok Leyland",
            shortCode = "AL",
            country = "India",
            tagline = "AVTR Modular Trucks & i-Gen6 BS6 Diesels",
            primaryColorHex = 0xFF0284C7,
            secondaryColorHex = 0xFF0F172A,
            categories = listOf(VehicleCategoryType.TRUCK),
            isIndianBrand = true
        ),
        ManufacturerBrand(
            id = "eicher_motors",
            name = "Eicher Motors / VECV",
            shortCode = "EICHER",
            country = "India",
            tagline = "Pro Series EUTECH6 & Volvo-Group Commercial Power",
            primaryColorHex = 0xFFB91C1C,
            secondaryColorHex = 0xFF1E293B,
            categories = listOf(VehicleCategoryType.TRUCK),
            isIndianBrand = true
        ),
        ManufacturerBrand(
            id = "force_motors",
            name = "Force Motors",
            shortCode = "FORCE",
            country = "India",
            tagline = "Gurkha 4x4, Traveller & Urbania FM 2.6 CRDi",
            primaryColorHex = 0xFF0F766E,
            secondaryColorHex = 0xFF1E293B,
            categories = listOf(VehicleCategoryType.CAR, VehicleCategoryType.TRUCK),
            isIndianBrand = true
        ),
        ManufacturerBrand(
            id = "bharatbenz",
            name = "BharatBenz",
            shortCode = "BB",
            country = "India",
            tagline = "Daimler Heavy-Duty 2823R/5528TT & BlueTec6",
            primaryColorHex = 0xFF334155,
            secondaryColorHex = 0xFF38BDF8,
            categories = listOf(VehicleCategoryType.TRUCK),
            isIndianBrand = true
        ),
        ManufacturerBrand(
            id = "mg_motor_india",
            name = "MG Motor India",
            shortCode = "MG",
            country = "India / UK",
            tagline = "ZS EV High-Voltage & Hector i-Smart ADAS",
            primaryColorHex = 0xFF991B1B,
            secondaryColorHex = 0xFF111827,
            categories = listOf(VehicleCategoryType.CAR),
            isIndianBrand = true
        ),
        ManufacturerBrand(
            id = "tvs_motor",
            name = "TVS Motor",
            shortCode = "TVS",
            country = "India",
            tagline = "Apache RT-FI Race Tuned & iQube Electric",
            primaryColorHex = 0xFF1E40AF,
            secondaryColorHex = 0xFFDC2626,
            categories = listOf(VehicleCategoryType.BIKE),
            isIndianBrand = true
        ),
        ManufacturerBrand(
            id = "bajaj_auto",
            name = "Bajaj Auto",
            shortCode = "BAJAJ",
            country = "India",
            tagline = "Pulsar DTS-i FI, Dominar & Chetak EV",
            primaryColorHex = 0xFF0369A1,
            secondaryColorHex = 0xFF0F172A,
            categories = listOf(VehicleCategoryType.BIKE),
            isIndianBrand = true
        ),
        ManufacturerBrand(
            id = "hero_motocorp",
            name = "Hero MotoCorp",
            shortCode = "HERO",
            country = "India",
            tagline = "XSens Programmed FI & Xpulse 200 4V",
            primaryColorHex = 0xFFE11D48,
            secondaryColorHex = 0xFF0F172A,
            categories = listOf(VehicleCategoryType.BIKE),
            isIndianBrand = true
        ),
        ManufacturerBrand(
            id = "royal_enfield",
            name = "Royal Enfield",
            shortCode = "RE",
            country = "India",
            tagline = "J-Series 350 & Sherpa 450 Ride-by-Wire",
            primaryColorHex = 0xFFB45309,
            secondaryColorHex = 0xFF1C1917,
            categories = listOf(VehicleCategoryType.BIKE),
            isIndianBrand = true
        ),
        ManufacturerBrand(
            id = "hyundai_india",
            name = "Hyundai India",
            shortCode = "HYU",
            country = "India / South Korea",
            tagline = "Creta U2 CRDi, Kappa Turbo & Bluelink CAN-FD",
            primaryColorHex = 0xFF1D4ED8,
            secondaryColorHex = 0xFF334155,
            categories = listOf(VehicleCategoryType.CAR),
            isIndianBrand = true
        ),
        ManufacturerBrand(
            id = "kia_india",
            name = "Kia India",
            shortCode = "KIA",
            country = "India / South Korea",
            tagline = "Seltos Smartstream G1.5 T-GDi & Carens CRDi",
            primaryColorHex = 0xFF111827,
            secondaryColorHex = 0xFFEF4444,
            categories = listOf(VehicleCategoryType.CAR),
            isIndianBrand = true
        ),
        ManufacturerBrand(
            id = "toyota_india",
            name = "Toyota India",
            shortCode = "TOY",
            country = "India / Japan",
            tagline = "Innova Hycross TNGA Strong Hybrid & Fortuner 1GD-FTV",
            primaryColorHex = 0xFFDC2626,
            secondaryColorHex = 0xFF1E293B,
            categories = listOf(VehicleCategoryType.CAR),
            isIndianBrand = true
        )
    )

    val models: List<VehicleModelSpec> = listOf(
        // JCB India
        VehicleModelSpec("mod-jcb-3dx", "jcb_india", VehicleCategoryType.JCB, "JCB 3DX Super / Plus", "2018 – 2026", "Backhoe Loader"),
        VehicleModelSpec("mod-jcb-4dx", "jcb_india", VehicleCategoryType.JCB, "JCB 4DX Powershift", "2019 – 2026", "Heavy Backhoe"),
        VehicleModelSpec("mod-jcb-nxt", "jcb_india", VehicleCategoryType.JCB, "JCB NXT 205 / 225LC", "2020 – 2026", "Tracked Excavator"),
        // Mahindra Backhoe + Car + Truck
        VehicleModelSpec("mod-mm-earthmaster", "mahindra", VehicleCategoryType.JCB, "Mahindra EarthMaster VX / SX", "2019 – 2026", "Backhoe Loader"),
        VehicleModelSpec("mod-mm-scorpion", "mahindra", VehicleCategoryType.CAR, "Mahindra Scorpio-N / XUV700", "2022 – 2026", "SUV"),
        VehicleModelSpec("mod-mm-blazo", "mahindra", VehicleCategoryType.TRUCK, "Mahindra Blazo X 28 / Furio 14", "2020 – 2026", "Heavy / ICV Truck"),
        // Tata Motors
        VehicleModelSpec("mod-tata-nexon-ev", "tata_motors", VehicleCategoryType.CAR, "Tata Nexon EV / Curvv EV", "2021 – 2026", "Ziptron HV EV"),
        VehicleModelSpec("mod-tata-harrier", "tata_motors", VehicleCategoryType.CAR, "Tata Harrier / Safari Kryotec", "2020 – 2026", "BS6 Diesel SUV"),
        VehicleModelSpec("mod-tata-prima", "tata_motors", VehicleCategoryType.TRUCK, "Tata Prima 5530.S / Signa 4825.TK", "2020 – 2026", "M&HCV Tractor/Tipper"),
        // Maruti Suzuki
        VehicleModelSpec("mod-ms-swift", "maruti_suzuki", VehicleCategoryType.CAR, "Maruti Suzuki Swift / Baleno Z12E-K12", "2019 – 2026", "Hatchback"),
        VehicleModelSpec("mod-ms-vitara", "maruti_suzuki", VehicleCategoryType.CAR, "Maruti Suzuki Grand Vitara Hybrid", "2022 – 2026", "SUV Smart/Strong Hybrid"),
        // Ashok Leyland
        VehicleModelSpec("mod-al-avtr", "ashok_leyland", VehicleCategoryType.TRUCK, "Ashok Leyland AVTR 2820 / 4825", "2020 – 2026", "Modular Heavy Truck"),
        VehicleModelSpec("mod-al-dost", "ashok_leyland", VehicleCategoryType.TRUCK, "Ashok Leyland Dost+ / Bada Dost", "2020 – 2026", "LCV"),
        // Eicher
        VehicleModelSpec("mod-eicher-pro", "eicher_motors", VehicleCategoryType.TRUCK, "Eicher Pro 2110 / Pro 6028", "2020 – 2026", "ICV / HD Truck"),
        // Force
        VehicleModelSpec("mod-force-traveller", "force_motors", VehicleCategoryType.TRUCK, "Force Traveller / Urbania", "2019 – 2026", "Commercial Van"),
        VehicleModelSpec("mod-force-gurkha", "force_motors", VehicleCategoryType.CAR, "Force Gurkha 4x4", "2021 – 2026", "4x4 Off-Roader"),
        // BharatBenz
        VehicleModelSpec("mod-bb-2823", "bharatbenz", VehicleCategoryType.TRUCK, "BharatBenz 2823R / 5528TT", "2020 – 2026", "HDT Tipper/Haulage"),
        // MG Motor
        VehicleModelSpec("mod-mg-windsor-ev", "mg_motor_india", VehicleCategoryType.CAR, "MG Windsor EV (38 / 51 kWh)", "2024 – 2026", "HV EV Electrical Manual • 324 Connectors"),
        VehicleModelSpec("mod-mg-zsev", "mg_motor_india", VehicleCategoryType.CAR, "MG ZS EV / Astor EV", "2022 – 2026", "HV Electric SUV"),
        VehicleModelSpec("mod-mg-hector", "mg_motor_india", VehicleCategoryType.CAR, "MG Hector / Astor", "2021 – 2026", "Connected SUV"),
        // TVS Motor
        VehicleModelSpec("mod-tvs-apache", "tvs_motor", VehicleCategoryType.BIKE, "TVS Apache RR 310 / RTR 200 4V", "2020 – 2026", "Performance FI Motorcycle"),
        VehicleModelSpec("mod-tvs-iqube", "tvs_motor", VehicleCategoryType.BIKE, "TVS iQube / Raider 125", "2021 – 2026", "EV Scooter / Commuter"),
        // Bajaj Auto
        VehicleModelSpec("mod-bajaj-pulsar", "bajaj_auto", VehicleCategoryType.BIKE, "Bajaj Pulsar NS200 / Dominar 400", "2020 – 2026", "DTS-i / FI Naked"),
        // Hero MotoCorp
        VehicleModelSpec("mod-hero-xpulse", "hero_motocorp", VehicleCategoryType.BIKE, "Hero Xpulse 200 4V / Splendor+ XTEC", "2020 – 2026", "XSens FI Bike"),
        // Royal Enfield
        VehicleModelSpec("mod-re-himalayan", "royal_enfield", VehicleCategoryType.BIKE, "Royal Enfield Himalayan 450 / Classic 350", "2021 – 2026", "Sherpa / J-Series"),
        // Hyundai India
        VehicleModelSpec("mod-hyu-creta", "hyundai_india", VehicleCategoryType.CAR, "Hyundai Creta / Venue", "2020 – 2026", "SUV"),
        // Kia India
        VehicleModelSpec("mod-kia-seltos", "kia_india", VehicleCategoryType.CAR, "Kia Seltos / Carens", "2020 – 2026", "SUV / MPV"),
        // Toyota India
        VehicleModelSpec("mod-toy-innova", "toyota_india", VehicleCategoryType.CAR, "Toyota Innova Hycross / Fortuner", "2021 – 2026", "Hybrid MPV / 4x4 SUV")
    )

    val variants: List<VehicleVariantSpec> = listOf(
        VehicleVariantSpec("var-jcb-3dx-sv", "mod-jcb-3dx", "jcb_india", "3DX EcoMAX Stage V / CEV-V", "JCB 430 TA-55", "3.0L 4-Cyl CRDi Diesel (55 kW / 400 Nm)", "Diesel", "CEV Stage V", "Bosch EDC17CV54 + MECU 0x27 + DCU 0x3D", "12V/24V", "4-Speed Synchro Shuttle"),
        VehicleVariantSpec("var-jcb-4dx-ps", "mod-jcb-4dx", "jcb_india", "4DX Powershift 4WD", "JCB 448 DieselMAX", "4.8L Turbo Intercooled (81 kW)", "Diesel", "CEV Stage IV/V", "JCB EMS + Powershift TCU", "12V", "4-Speed Powershift"),
        VehicleVariantSpec("var-mm-earth", "mod-mm-earthmaster", "mahindra", "EarthMaster VX 4WD", "mDI 3200 CRDe", "3.5L CRDe Diesel (74 HP)", "Diesel", "CEV-IV / BS-IV", "Bosch EDC17 + Hydraulic Controller", "12V", "4F/4R Synchro"),
        VehicleVariantSpec("var-tata-nexon-lr", "mod-tata-nexon-ev", "tata_motors", "Nexon EV Long Range (45 kWh)", "Ziptron PMSM", "106 kW Permanent Magnet Synchronous Motor (320V-400V)", "Electric (LFP)", "ZEV", "VCU + BMS + MCU (CAN-FD)", "400V HV / 12V Aux", "Single-Speed Reduction"),
        VehicleVariantSpec("var-tata-prima-5530", "mod-tata-prima", "tata_motors", "Prima 5530.S 6x4", "Cummins ISBe 6.7L", "6.7L 6-Cyl Turbo CRDi (300 HP / 1100 Nm)", "Diesel", "BS6 Phase 2", "Cummins CM2350 + SCR DCU + WABCO EBS", "24V Dual", "9-Speed Eaton"),
        VehicleVariantSpec("var-mm-scorpion-d", "mod-mm-scorpion", "mahindra", "Scorpio-N Z8L 4Xplor", "2.2L mHawk Gen2", "2184 cc Turbo Diesel (175 PS / 400 Nm)", "Diesel", "BS6.2", "Bosch MD1CS018 + 4Xplor TCCU", "12V", "6-Speed AT / MT"),
        VehicleVariantSpec("var-ms-swift-z12", "mod-ms-swift", "maruti_suzuki", "Swift ZXi+ AMT", "Z12E 3-Cyl DualJet", "1197 cc Dual VVT Petrol (82 PS)", "Petrol / CNG", "BS6.2 OBD2B", "Denso / Bosch ECM + AGS TCU", "12V", "5-Speed MT / AGS"),
        VehicleVariantSpec("var-al-avtr-2820", "mod-al-avtr", "ashok_leyland", "AVTR 2820 6x4 Tipper", "H6 i-Gen6", "5.7L 6-Cyl Diesel (200 HP / 700 Nm)", "Diesel", "BS6 OBD-II", "Delphi DCM7.24 + Mid-NOx SCR", "24V", "6/9-Speed Cable Shift"),
        VehicleVariantSpec("var-eicher-2110", "mod-eicher-pro", "eicher_motors", "Pro 2110XP EUTECH6", "E494 4V CRS", "3.8L 4-Valve CRDi (160 HP / 500 Nm)", "Diesel", "BS6 Phase 2", "Volvo/VECV EMS + Eaton 7-Speed", "24V", "7-Speed"),
        VehicleVariantSpec("var-force-urb", "mod-force-traveller", "force_motors", "Urbania 13-Seater", "FM 2.6 CR ED", "2596 cc Mercedes-Derived CRDi (115 HP)", "Diesel", "BS6.2", "Bosch EDC17C55 + Bosch ESP 9.1", "12V", "5-Speed G32"),
        VehicleVariantSpec("var-bb-2823", "mod-bb-2823", "bharatbenz", "2823R / 2828C", "OM 926 BlueTec6", "7.2L 6-Cyl Diesel (280 HP / 1100 Nm)", "Diesel", "BS6", "Daimler MCM2.1 + ACM2.1", "24V", "9-Speed G131"),
        VehicleVariantSpec("var-mg-windsor-ev", "mod-mg-windsor-ev", "mg_motor_india", "Windsor EV 38 / 51 kWh (LV0–LV3)", "TZ180XS2A0", "100 kW Integrated Drive Motor (360 / 460 km CLTC)", "Electric", "ZEV", "VCU K114D + BMS A4 + Drive Motor K107 + Gateway K56", "HV Traction / 12V LV", "Single-Speed Reduction"),
        VehicleVariantSpec("var-mg-zsev", "mod-mg-zsev", "mg_motor_india", "ZS EV Exclusive Pro", "TZ204XS105K02", "130 kW EV Traction Motor (50.3 kWh NMC)", "Electric", "ZEV", "BMS + PEB Inverter + ADAS Radar", "400V HV", "Single-Speed"),
        VehicleVariantSpec("var-tvs-rr310", "mod-tvs-apache", "tvs_motor", "Apache RR 310 BTO", "312.2 cc Reverse Inclined", "DOHC 4-Valve Liquid-Cooled (38 PS)", "Petrol", "BS6 OBD2B", "Bosch MSE 8.0 Ride-by-Wire + Dual-Ch ABS", "12V", "6-Speed Slipper"),
        VehicleVariantSpec("var-bajaj-ns200", "mod-bajaj-pulsar", "bajaj_auto", "Pulsar NS200 USD ABS", "199.5 cc Triple-Spark", "SOHC 4-Valve Liquid-Cooled FI (24.5 PS)", "Petrol", "BS6.2 OBD2", "Bosch MSE 6.0 FI + Grimeca/Bosch ABS", "12V", "6-Speed"),
        VehicleVariantSpec("var-hero-xpulse", "mod-hero-xpulse", "hero_motocorp", "Xpulse 200 4V Pro", "199.6 cc Oil-Cooled", "4-Valve XSens Programmed FI (19.1 PS)", "Petrol", "BS6 OBD2", "Keihin/Hero XSens ECU (16-Sensor Array)", "12V", "5-Speed"),
        VehicleVariantSpec("var-re-himalayan", "mod-re-himalayan", "royal_enfield", "Himalayan 450 Kamet", "Sherpa 452 cc", "DOHC Liquid-Cooled Ride-by-Wire (40 PS)", "Petrol", "BS6 OBD2B", "Bosch EMS + Switchable Dual ABS", "12V", "6-Speed"),
        VehicleVariantSpec("var-hyu-creta", "mod-hyu-creta", "hyundai_india", "Creta SX(O) 1.5 CRDi", "U2 1.5 VGT", "1493 cc 4-Cyl VGT CRDi (116 PS)", "Diesel", "BS6.2", "Bosch MD1CS012 + SmartSense ADAS", "12V", "6-Speed AT / MT"),
        VehicleVariantSpec("var-kia-seltos", "mod-kia-seltos", "kia_india", "Seltos GTX+ T-GDi", "Smartstream G1.5 T-GDi", "1482 cc Direct Injection Turbo Petrol (160 PS)", "Petrol", "BS6.2", "Continental/Kefico GDI ECU + DCT TCU", "12V", "7-Speed DCT"),
        VehicleVariantSpec("var-toy-hycross", "mod-toy-innova", "toyota_india", "Innova Hycross ZX(O)", "M20A-FXS 5th-Gen", "2.0L Atkinson Hybrid + NiMH HV Pack (186 PS)", "Strong Hybrid", "BS6.2", "Toyota HV ECU + Denso ECM + e-CVT", "201.6V HV / 12V", "e-CVT")
    )

    val brandLinkedDtcs: List<EnrichedDtcEntry> = listOf(
        // TRUCK SAE J1939 & BS6 Codes (Tata Prima, Ashok Leyland, BharatBenz, Eicher)
        EnrichedDtcEntry(
            id = "dtc-trk-spn3251",
            code = "SPN-3251",
            title = "DPF Differential Pressure Too High — Soot Overload",
            description = "Diesel Particulate Filter differential pressure exceeded BS6 regeneration threshold (typically > 24 kPa at rated exhaust flow).",
            faultCategory = "SPN-FMI",
            systemName = "Aftertreatment & DPF",
            vehicleCategory = VehicleCategoryType.TRUCK,
            manufacturerId = "tata_motors",
            manufacturerName = "Tata Motors",
            compatibleModels = listOf("Tata Prima 5530.S", "Tata Signa 4825.TK", "Ashok Leyland AVTR 2820", "BharatBenz 2823R"),
            possibleCauses = listOf(
                "Clogged DPF ceramic substrate due to aborted parked regenerations",
                "Split or melted silicone hoses on DPF differential pressure sensor",
                "Faulty 7th injector / fuel doser causing incomplete soot burn-off",
                "Excessive engine blow-by or injector overfueling contaminating DPF"
            ),
            symptoms = listOf("Amber/Red DPF lamp + Check Engine MIL", "Engine torque derate limited to 1500 RPM", "High exhaust backpressure and sluggish pull on grades"),
            diagnosticProcedure = listOf(
                "Connect J1939 HD scan tool and read DPF soot load % and differential pressure (kPa) at idle vs 1800 RPM.",
                "Inspect both stainless & silicone reference tubes between DPF inlet/outlet and Delta-P sensor for blockage or cracks.",
                "Check 5.0V reference and sensor signal voltage (nominal 0.5–1.0V at idle)."
            ),
            testingProcedure = listOf(
                "Measure Delta-P sensor voltage with KOEO (0.48–0.55V) and compressed air check (linear climb up to 4.5V).",
                "Run Exhaust Backpressure & Parked DPF Regen command if soot load is < 85%; otherwise remove DPF for thermal/pneumatic ash cleaning."
            ),
            requiredTools = listOf("SAE J1939 Heavy-Duty Diagnostic Scanner", "Digital Multimeter", "0-100 kPa Pressure Calibrator", "IR Pyrometer"),
            repairSolutions = listOf("Replace cracked Delta-P silicone hoses", "Perform forced stationary DPF regeneration or ultrasonic DPF cleaning", "Reset DPF ash/soot counter in ECM"),
            resetVerificationProcedure = listOf("Run Service DPF Ash Reset in Cummins/Delphi scanner, verify Delta-P < 3.5 kPa at idle, and road test 15 minutes."),
            relatedPartsAndSensors = listOf("DPF Differential Pressure Sensor", "Exhaust Gas Temp (EGT) Sensors T4/T5", "DOC/DPF Assembly"),
            manufacturerSpecificNote = "Tata Prima CM2350 & BharatBenz ACM2.1 trigger 25% torque derate if soot exceeds 120%.",
            severity = "HIGH",
            provenance = KnowledgeSourceProvenance.VERIFIED_OEM
        ),
        EnrichedDtcEntry(
            id = "dtc-trk-spn4364",
            code = "SPN-4364",
            title = "SCR NOx Conversion Efficiency Low (AdBlue / DEF Fault)",
            description = "Downstream NOx sensor indicates insufficient NOx reduction across the SCR catalyst, risking BS6 emission inducement.",
            faultCategory = "SPN-FMI",
            systemName = "SCR & DEF Dosing",
            vehicleCategory = VehicleCategoryType.TRUCK,
            manufacturerId = "ashok_leyland",
            manufacturerName = "Ashok Leyland",
            compatibleModels = listOf("Ashok Leyland AVTR 2820 / 4825", "Eicher Pro 2110 / Pro 6028", "Tata Prima 5530.S"),
            possibleCauses = listOf(
                "Diluted or contaminated AdBlue/DEF urea concentration (< 32.5%)",
                "Crystallized DEF nozzle tip blocking atomization spray",
                "Failed DEF supply pump pressure (< 5.0 bar) or drifted downstream NOx sensor"
            ),
            symptoms = listOf("DEF warning lamp + inducement countdown alert", "White urea crust around exhaust mixer", "Vehicle speed limited to 20 km/h if ignored"),
            diagnosticProcedure = listOf(
                "Test AdBlue sample with urea refractometer (must read 31.8–33.2%).",
                "Command DEF Dosing Override Test into graduated cylinder (target 50-100 ml/min depending on OEM).",
                "Check 24V power & J1939 CAN resistance (60 Ohm) on Upstream & Downstream NOx sensors."
            ),
            testingProcedure = listOf("Verify DEF pump pressure holds 5.0–9.0 bar during dosing test and inspect nozzle spray cone pattern."),
            requiredTools = listOf("Urea Refractometer", "J1939 Scanner", "Graduated Measuring Cylinder", "Multimeter"),
            repairSolutions = listOf("Flush DEF tank and refill ISO 22241 certified AdBlue", "Clean or replace crystallized DEF injector & supply filter", "Replace faulty NOx sensor and run SCR Inducement Reset"),
            resetVerificationProcedure = listOf("Run SCR Conversion Efficiency Test drive (exhaust temp > 240°C for 10 min) until inducement timer clears."),
            relatedPartsAndSensors = listOf("DEF Dosing Injector", "Downstream NOx Sensor (24V CAN)", "DEF Supply Pump Filter"),
            manufacturerSpecificNote = "Ashok Leyland Delphi DCM7.24 requires 20-minute highway load run at > 250°C SCR bed temp to self-clear.",
            severity = "CRITICAL",
            provenance = KnowledgeSourceProvenance.VERIFIED_OEM
        ),
        EnrichedDtcEntry(
            id = "dtc-trk-spn639",
            code = "U0100-TRK",
            title = "J1939 CAN Backbone Bus Off — Engine ECM / EBS Communication Lost",
            description = "Instrument cluster or EBS braking controller lost periodic SAE J1939 PGN broadcast from Engine ECM on 250/500 kbps CAN.",
            faultCategory = "U",
            systemName = "J1939 CAN Network",
            vehicleCategory = VehicleCategoryType.TRUCK,
            manufacturerId = "bharatbenz",
            manufacturerName = "BharatBenz",
            compatibleModels = listOf("BharatBenz 2823R / 5528TT", "Eicher Pro 2110 / Pro 6028"),
            possibleCauses = listOf("Open CAN-H/CAN-L twisted pair wire near cab tilt hinge", "Missing or damaged 120-Ohm terminating resistor", "24V chassis alternator overvoltage spike knocking out transceiver"),
            symptoms = listOf("Multiple gauges drop to zero", "ABS/EBS and Engine Stop lamps simultaneously lit", "No-crank or limp mode"),
            diagnosticProcedure = listOf("Switch battery master isolator OFF and measure Pin C to Pin D resistance at 9-pin J1939 port (target 60 ± 5 Ohms)."),
            testingProcedure = listOf("With ignition ON, check CAN-H (2.5–3.5V) and CAN-L (1.5–2.5V) and verify zero short to 24V B+ or chassis ground."),
            requiredTools = listOf("Digital Multimeter", "Oscilloscope", "9-Pin Deutsch Breakout Lead"),
            repairSolutions = listOf("Repair chafed twisted-pair CAN harness at cab hinge", "Replace corroded 120-Ohm backbone terminator"),
            resetVerificationProcedure = listOf("Clear inactive CAN faults across MCM, ACM, and ICUC modules and verify clean live RPM/torque frames."),
            relatedPartsAndSensors = listOf("Cab-to-Chassis J1939 Harness", "120-Ohm CAN Terminator", "MCM2.1 Engine Controller"),
            manufacturerSpecificNote = "Check cab-tilt flex loop first on BharatBenz & Tata Prima tippers.",
            severity = "CRITICAL",
            provenance = KnowledgeSourceProvenance.VERIFIED_OEM
        ),
        // BIKE OBD2 / FI Codes (TVS, Bajaj, Hero, Royal Enfield)
        EnrichedDtcEntry(
            id = "dtc-bike-p0122",
            code = "P0122-FI",
            title = "Throttle Position Sensor (TPS) Circuit Low Input",
            description = "Motorcycle FI ECU detected TPS signal below 0.35V (expected 0.55–0.75V closed throttle / 4.2–4.6V WOT).",
            faultCategory = "P",
            systemName = "Throttle Body & FI",
            vehicleCategory = VehicleCategoryType.BIKE,
            manufacturerId = "tvs_motor",
            manufacturerName = "TVS Motor",
            compatibleModels = listOf("TVS Apache RR 310 / RTR 200 4V", "Bajaj Pulsar NS200 / Dominar 400", "Royal Enfield Himalayan 450"),
            possibleCauses = listOf("Broken 5V reference wire near steering headstock harness", "Moisture corrosion inside 3-pin TPS or throttle body connector", "Worn TPS carbon track causing dead spots"),
            symptoms = listOf("MIL Check Engine light ON", "Jerky low-RPM throttle response or stalling at traffic stops", "High idle RPM"),
            diagnosticProcedure = listOf(
                "Connect 6-pin Euro5/OBD2B motorcycle adapter cable and inspect live TPS % sweep from 0% to 100%.",
                "Back-probe TPS connector: verify 5.0V supply, sensor ground < 0.1V, and smooth linear signal climb."
            ),
            testingProcedure = listOf("Wiggle harness around steering neck while watching live voltage for sudden drops to 0.0V."),
            requiredTools = listOf("OBD2B 6-Pin Red Motorcycle Adapter", "Multimeter with Fine Back-Probes", "Contact Cleaner"),
            repairSolutions = listOf("Splice broken headstock wire with heat-shrink crimp", "Replace throttle body TPS sensor & perform ECU TPS closed-throttle reset"),
            resetVerificationProcedure = listOf("Turn ignition ON/OFF 3 times or run Scanner TPS Zero-Learn, clear DTC, and verify smooth acceleration."),
            relatedPartsAndSensors = listOf("3-in-1 Throttle Body Sensor Module (TPS/MAP/IAT)", "Main Frame Wiring Harness"),
            manufacturerSpecificNote = "TVS Apache RT-FI & Hero XSens integrate TPS, MAP, and IAT inside one sealed throttle-body sensor unit.",
            severity = "HIGH",
            provenance = KnowledgeSourceProvenance.VERIFIED_OEM
        ),
        EnrichedDtcEntry(
            id = "dtc-bike-c0035",
            code = "C0035-ABS",
            title = "Front Wheel Speed Sensor (ABS Tone Ring) Signal Fault",
            description = "Motorcycle ABS HECU detected missing or erratic wheel pulse frequency from front wheel Hall sensor compared to rear wheel.",
            faultCategory = "C",
            systemName = "ABS Braking System",
            vehicleCategory = VehicleCategoryType.BIKE,
            manufacturerId = "bajaj_auto",
            manufacturerName = "Bajaj Auto",
            compatibleModels = listOf("Bajaj Pulsar NS200 / Dominar 400", "TVS Apache RR 310", "Royal Enfield Himalayan 450", "Hero Xpulse 200 4V"),
            possibleCauses = listOf("Bent ABS pulser tone ring after pothole impact or wheel refit", "Excessive air gap (> 1.5 mm) between sensor tip and slotted ring", "Pinched front ABS sensor cable against fork mudguard bracket"),
            symptoms = listOf("ABS warning lamp stays permanently lit above 10 km/h", "Front ABS anti-lock pulsing disabled (conventional braking remains)", "Speedometer reads 0 km/h on front-pickup bikes"),
            diagnosticProcedure = listOf(
                "Inspect tone ring runout by spinning front wheel on paddock stand — check for missing teeth or mud buildup.",
                "Measure air gap with non-magnetic feeler gauge (target 0.4 – 1.2 mm)."
            ),
            testingProcedure = listOf("Disconnect 2-pin ABS sensor plug under headlamp cowl and verify 12V supply + clean square-wave pulse while spinning wheel."),
            requiredTools = listOf("Feeler Gauge", "Multimeter / Mini Scope", "Motorcycle Diagnostic Scanner"),
            repairSolutions = listOf("Straighten or replace warped ABS tone ring", "Re-route/replace pinched front wheel speed sensor"),
            resetVerificationProcedure = listOf("Clear ABS memory and ride above 15 km/h to verify ABS warning lamp extinguishes."),
            relatedPartsAndSensors = listOf("Front ABS Hall Speed Sensor", "48-Slot ABS Pulser Ring", "Bosch 9.1MB / 10 ABS Modulator"),
            manufacturerSpecificNote = "Always torque axle pinch bolts evenly before checking ABS tone ring air gap.",
            severity = "HIGH",
            provenance = KnowledgeSourceProvenance.VERIFIED_OEM
        ),
        EnrichedDtcEntry(
            id = "dtc-bike-p0230",
            code = "P0230-FI",
            title = "In-Tank Fuel Pump Primary Relay / Pressure Circuit Fault",
            description = "Fuel pump prime pulse failed or current draw out of range during ignition key-ON cycle.",
            faultCategory = "P",
            systemName = "Fuel Injection System",
            vehicleCategory = VehicleCategoryType.BIKE,
            manufacturerId = "hero_motocorp",
            manufacturerName = "Hero MotoCorp",
            compatibleModels = listOf("Hero Xpulse 200 4V / Splendor+ XTEC", "Royal Enfield Himalayan 450 / Classic 350"),
            possibleCauses = listOf("Weak 12V battery (< 11.2V) or blown EFI 10A/15A fuse", "Clogged in-tank fuel pump strainer causing pump lockup", "Faulty bank-angle (lean) cut-off sensor locking out fuel relay"),
            symptoms = listOf("No 3-second pump priming hum when turning key ON", "Crank but no start", "Engine stalls on steep inclines or hot restarts"),
            diagnosticProcedure = listOf("Check battery resting voltage (≥ 12.6V) and listen for 3-second prime hum at fuel tank cap."),
            testingProcedure = listOf("Connect inline fuel pressure gauge to tank quick-disconnect: target 2.9–3.2 bar (42-46 PSI) steady."),
            requiredTools = listOf("3.5 Bar Fuel Pressure Test Kit", "Multimeter", "Pin-to-Socket Test Leads"),
            repairSolutions = listOf("Replace clogged in-tank micro strainer & fuel pump motor", "Clean relay pins or reset side-stand/rollover sensor"),
            resetVerificationProcedure = listOf("Verify 3.0 bar prime pressure holds > 2.2 bar for 5 minutes after key-OFF and run 3 clean starts."),
            relatedPartsAndSensors = listOf("In-Tank EFI Fuel Pump Module", "Fuel Injector Solenoid", "Rollover / Bank Angle Sensor"),
            manufacturerSpecificNote = "On Hero XSens & Royal Enfield 350, low fuel (< 1.5L) rapidly overheats submerged fuel pump motors.",
            severity = "HIGH",
            provenance = KnowledgeSourceProvenance.VERIFIED_OEM
        ),
        // CAR EV & Indian OEM Codes (Tata Nexon EV, MG ZS EV, Maruti, Hyundai, Kia, Toyota)
        EnrichedDtcEntry(
            id = "dtc-car-ev-p0aa6",
            code = "P0AA6-EV",
            title = "High-Voltage Battery Pack Isolation Resistance Fault",
            description = "BMS Isolation Monitoring Device detected DC bus-to-chassis leakage below OEM threshold (< 500 Ohm/V).",
            faultCategory = "P",
            systemName = "HV Battery & BMS",
            vehicleCategory = VehicleCategoryType.CAR,
            manufacturerId = "tata_motors",
            manufacturerName = "Tata Motors",
            compatibleModels = listOf("Tata Nexon EV / Curvv EV", "MG ZS EV / Windsor EV", "Maruti Suzuki Grand Vitara Hybrid"),
            possibleCauses = listOf("Moisture ingress inside underbody HV orange junction box or compressor", "Chafed 400V DC PTC cabin heater or A/C compressor harness", "Coolant leak inside battery thermal cold-plate manifold"),
            symptoms = listOf("HV Critical Red Stop / Ready Light Disabled", "AC/DC fast charging aborted immediately", "Vehicle refuses to shift into Drive"),
            diagnosticProcedure = listOf(
                "Wear Class-0 1000V insulated gloves, remove Manual Service Disconnect (MSD), and wait 10 minutes for bus discharge (< 20V).",
                "Read BMS isolation resistance PIDs (R_iso Positive & R_iso Negative in kOhm) to locate whether fault is on HV+ or HV- bus."
            ),
            testingProcedure = listOf("Isolate sub-branches (A/C compressor, PTC heater, OBC, Traction Inverter) one at a time and test at 500V DC with Megger (> 100 MOhm pass)."),
            requiredTools = listOf("CAT IV 1000V Insulation Tester (Megger)", "Class-0 1000V Insulated Gloves", "OEM EV Diagnostic Scanner"),
            repairSolutions = listOf("Dry & re-seal corroded HV interlock connector / replace leaking e-Compressor or PTC heater", "Repair battery pack breather/gasket seal"),
            resetVerificationProcedure = listOf("Verify > 150 MOhm pack isolation on Megger, reinsert MSD, clear latched BMS isolation DTC, and verify DC fast charge initiation."),
            relatedPartsAndSensors = listOf("500A HV Main Contactor", "Electric A/C Scroll Compressor", "BMS Isolation Sensor Board"),
            manufacturerSpecificNote = "Tata Ziptron BMS latches HV lockout after 3 consecutive isolation trips — requires authorized BMS unlock after physical repair.",
            severity = "CRITICAL",
            provenance = KnowledgeSourceProvenance.VERIFIED_OEM
        ),
        EnrichedDtcEntry(
            id = "dtc-car-p0193",
            code = "P0193",
            title = "Fuel Rail Pressure Sensor A Circuit High Input",
            description = "Common Rail Pressure sensor signal exceeded 4.85V (open ground wire or faulty rail sensor).",
            faultCategory = "P",
            systemName = "CRDi Fuel Rail",
            vehicleCategory = VehicleCategoryType.CAR,
            manufacturerId = "mahindra",
            manufacturerName = "Mahindra",
            compatibleModels = listOf("Mahindra Scorpio-N / XUV700", "Hyundai Creta / Venue", "Tata Harrier / Safari Kryotec", "Force Urbania"),
            possibleCauses = listOf("Open ground wire on 3-pin rail pressure sensor", "Short to 5V reference or 12V battery feed inside engine harness", "Internal piezo bridge failure in Bosch rail pressure sensor"),
            symptoms = listOf("Immediate hard crank or limp mode capped at 2000 RPM", "Check Engine MIL ON", "Heavy diesel knock if rail regulator sticks full-high"),
            diagnosticProcedure = listOf("Check KOEO rail pressure PID: if it reads max (~2000–2500 bar) with engine off, suspect open sensor ground or faulty sensor."),
            testingProcedure = listOf("Back-probe 3-pin rail sensor: Pin 1 GND < 0.05V, Pin 3 Ref = 5.0V ± 0.1V, Pin 2 Signal = 0.5V KOEO / ~1.2V idle."),
            requiredTools = listOf("True-RMS Digital Multimeter", "OBD-II Scanner", "27mm Deep Rail Sensor Socket"),
            repairSolutions = listOf("Repair broken sensor ground wire back to ECM", "Replace Bosch Fuel Rail Pressure Sensor (torque to OEM 70 Nm spec — never reuse damaged sealing cone)"),
            resetVerificationProcedure = listOf("Clear DTC, monitor idle rail pressure stability (280–340 bar ± 10 bar), and run road acceleration test."),
            relatedPartsAndSensors = listOf("Bosch Common Rail Pressure Sensor", "IMV Metering Valve", "3-Pin Rail Sub-Harness"),
            manufacturerSpecificNote = "Always verify zero fuel weeping at high-pressure cone (2000 bar hazard) after replacement.",
            severity = "CRITICAL",
            provenance = KnowledgeSourceProvenance.VERIFIED_OEM
        )
    ) + EvModuleDtcCatalog.buildEnrichedDtcs()

    /**
     * Expanded Warning Symbols merging existing 20+ Car/JCB WarningLightsCatalog items with dedicated
     * ABS/EBD/ESP/TPMS/Airbag, Battery/Charging, Electrical/Sensor, Truck J1939/Air-Brake, and Bike FI/ABS symbols.
     */
    fun buildAllWarningSymbols(): List<VehicleWarningSymbol> {
        val bridged = WarningLightsCatalog.allSymbols.map { wl ->
            val mappedCats = buildList {
                if (wl.vehicleTypes.any { it.filterGroup == "CAR" || it.filterGroup == "DIESEL" || it.filterGroup == "EV" }) {
                    add(VehicleCategoryType.CAR)
                }
                if (wl.vehicleTypes.any { it.filterGroup == "JCB" }) {
                    add(VehicleCategoryType.JCB)
                }
                if (wl.vehicleTypes.any { it.filterGroup == "DIESEL" } ||
                    wl.id in listOf("oil_pressure", "coolant_temp", "battery_charging", "brake_warning", "abs_warning", "adblue_def", "dpf_filter")
                ) {
                    add(VehicleCategoryType.TRUCK)
                }
                if (wl.id in listOf("check_engine_mil", "oil_pressure", "coolant_temp", "battery_charging", "abs_warning", "low_fuel", "high_beam")) {
                    add(VehicleCategoryType.BIKE)
                }
            }.ifEmpty { listOf(VehicleCategoryType.CAR) }.distinct()

            VehicleWarningSymbol(
                id = "sym_${wl.id}",
                symbolIconKey = wl.id,
                title = wl.englishName,
                hindiTitle = wl.hindiName,
                categoryLabel = wl.category.displayName,
                vehicleCategories = mappedCats,
                indicatorColorName = wl.indicatorColor.filterKey,
                severity = wl.warningLevel.filterKey,
                meaning = wl.meaningEn,
                possibleCauses = wl.possibleCausesEn,
                troubleshootingSteps = wl.troubleshootingSteps,
                solutionSummary = wl.immediateActionEn,
                relatedDtcCodes = relatedDtcsForSymbol(wl.id),
                manufacturerIds = emptyList(),
                provenance = KnowledgeSourceProvenance.FACTORY_CATALOG
            )
        }

        val specializedAdditions = listOf(
            VehicleWarningSymbol(
                id = "sym_jcb_hyd_oil_temp",
                symbolIconKey = "coolant_temp",
                title = "Hydraulic Oil Overheating Warning (JCB)",
                hindiTitle = "हाइड्रोलिक ऑयल अत्यधिक गर्म",
                categoryLabel = "Hydraulic & Transmission",
                vehicleCategories = listOf(VehicleCategoryType.JCB),
                indicatorColorName = "RED",
                severity = "CRITICAL",
                meaning = "Hydraulic reservoir temperature has exceeded 95°C due to continuous relief blow-off or clogged oil cooler.",
                possibleCauses = listOf("Clogged front radiator/hydraulic oil cooler matrix", "Main Relief Valve (MRV) stuck partially open bypassing at 250 bar", "Low ISO VG 46 hydraulic oil level"),
                troubleshootingSteps = listOf("Clean cooler fins with compressed air", "Check tank sight glass oil level with boom lowered", "Measure MRV relief pressure at main test port (250 ± 5 bar)"),
                solutionSummary = "Stop digging/loading immediately, let engine idle 5 minutes to circulate cooled oil, and clear radiator fins.",
                relatedDtcCodes = listOf("JCB-2001", "SPN-1638"),
                manufacturerIds = listOf("jcb_india", "mahindra"),
                provenance = KnowledgeSourceProvenance.VERIFIED_OEM
            ),
            VehicleWarningSymbol(
                id = "sym_jcb_hyd_filter_clog",
                symbolIconKey = "hyd_filter",
                title = "Hydraulic Filter Blocked / Bypass Alert",
                hindiTitle = "हाइड्रोलिक फ़िल्टर चोक चेतावनी",
                categoryLabel = "Hydraulic & Transmission",
                vehicleCategories = listOf(VehicleCategoryType.JCB),
                indicatorColorName = "YELLOW",
                severity = "HIGH",
                meaning = "Differential pressure switch across the hydraulic return/suction filter tripped indicating oil restriction.",
                possibleCauses = listOf("Saturated hydraulic return filter element past 500-hr schedule", "Water emulsion in hydraulic oil", "Faulty 2-wire bypass pressure switch"),
                troubleshootingSteps = listOf("Check oil clarity for milky water contamination", "Inspect filter element pleats for brass/steel pump particles", "Test pressure switch continuity with engine warm"),
                solutionSummary = "Replace OEM hydraulic return filter and inspect suction strainer before pump cavitation occurs.",
                relatedDtcCodes = listOf("JCB-2004"),
                manufacturerIds = listOf("jcb_india", "mahindra"),
                provenance = KnowledgeSourceProvenance.VERIFIED_OEM
            ),
            VehicleWarningSymbol(
                id = "sym_truck_air_brake_low",
                symbolIconKey = "brake_warning",
                title = "Dual-Circuit Air Brake Pressure Low (< 6.0 Bar)",
                hindiTitle = "एयर ब्रेक प्रेशर कम (ट्रक)",
                categoryLabel = "Pneumatic Braking & Safety",
                vehicleCategories = listOf(VehicleCategoryType.TRUCK),
                indicatorColorName = "RED",
                severity = "CRITICAL",
                meaning = "Primary or secondary air reservoir pressure is below 6.0 bar — spring parking brakes may lock automatically.",
                possibleCauses = listOf("Leaking air dryer purge valve or burst trailer gladhand hose", "Faulty air compressor unloader governor", "Blocked air dryer desiccant cartridge"),
                troubleshootingSteps = listOf("Build air at 1200 RPM and check cut-out at 8.5–10.0 bar", "Listen for air hiss at relay valves and brake chambers", "Inspect dual-needle dash gauge Circuit 1 vs Circuit 2"),
                solutionSummary = "DO NOT MOVE TRUCK until both air pressure gauges pass 7.5 bar and warning buzzer stops.",
                relatedDtcCodes = listOf("SPN-1086", "U0100-TRK"),
                manufacturerIds = listOf("tata_motors", "ashok_leyland", "bharatbenz", "eicher_motors", "mahindra"),
                provenance = KnowledgeSourceProvenance.VERIFIED_OEM
            ),
            VehicleWarningSymbol(
                id = "sym_truck_exhaust_brake",
                symbolIconKey = "glow_plug",
                title = "Exhaust Brake / Jake Retarder Active",
                hindiTitle = "एग्जॉस्ट ब्रेक सक्रिय",
                categoryLabel = "Transmission & Retarder",
                vehicleCategories = listOf(VehicleCategoryType.TRUCK),
                indicatorColorName = "GREEN",
                severity = "INFORMATIONAL",
                meaning = "Exhaust butterfly valve or engine compression retarder is active to control downhill descent speed.",
                possibleCauses = listOf("Driver stalk switch engaged during downhill braking", "Stuck exhaust brake solenoid if staying ON under throttle"),
                troubleshootingSteps = listOf("Confirm stalk switch is OFF on flat roads", "Check 24V solenoid actuation and air cylinder travel"),
                solutionSummary = "Normal operation on descents; if stuck ON, inspect exhaust flap air cylinder and clutch/TPS cutout switches.",
                relatedDtcCodes = listOf("SPN-3251"),
                manufacturerIds = listOf("tata_motors", "ashok_leyland", "bharatbenz", "eicher_motors"),
                provenance = KnowledgeSourceProvenance.VERIFIED_OEM
            ),
            VehicleWarningSymbol(
                id = "sym_bike_fi_sensor",
                symbolIconKey = "check_engine_mil",
                title = "Motorcycle FI / Engine Sensor Warning",
                hindiTitle = "बाइक FI सेंसर चेतावनी लाइट",
                categoryLabel = "Fuel Injection & Sensors",
                vehicleCategories = listOf(VehicleCategoryType.BIKE),
                indicatorColorName = "YELLOW",
                severity = "HIGH",
                meaning = "OBD2 / FI ECU detected an out-of-range reading on TPS, O2 sensor, engine oil temp, or fuel injector.",
                possibleCauses = listOf("Loose battery terminal causing voltage dips", "Damaged O2 sensor wire near exhaust header", "TPS or MAP sensor signal fault"),
                troubleshootingSteps = listOf("Connect 6-pin Euro5 OBD2B adapter under pillion seat", "Read blink/DTC code and check battery voltage (12.6V static / 14.2V running)"),
                solutionSummary = "Scan ECU DTC code and inspect sensor plugs under tank/seat before riding long distances.",
                relatedDtcCodes = listOf("P0122-FI", "P0230-FI"),
                manufacturerIds = listOf("tvs_motor", "bajaj_auto", "hero_motocorp", "royal_enfield"),
                provenance = KnowledgeSourceProvenance.VERIFIED_OEM
            ),
            VehicleWarningSymbol(
                id = "sym_bike_side_stand_immobilizer",
                symbolIconKey = "tpms",
                title = "Side-Stand Cut-Off / Immobilizer Interlock",
                hindiTitle = "साइड स्टैंड / इमोबिलाइज़र इंटरलॉक",
                categoryLabel = "Electrical & Safety Interlocks",
                vehicleCategories = listOf(VehicleCategoryType.BIKE),
                indicatorColorName = "YELLOW",
                severity = "MEDIUM",
                meaning = "Gear engaged with side-stand down or Hall magnetic stand sensor/key transponder failed to authenticate.",
                possibleCauses = listOf("Mud-jammed side-stand return spring or magnet", "Broken side-stand Hall sensor wire", "Immobilizer antenna ring loose around ignition barrel"),
                troubleshootingSteps = listOf("Retract stand fully and inspect gap to Hall switch", "Test neutral switch & clutch diode continuity"),
                solutionSummary = "Clean side-stand pivot/sensor; bypass check only in workshop to verify faulty switch.",
                relatedDtcCodes = listOf("P0230-FI"),
                manufacturerIds = listOf("tvs_motor", "bajaj_auto", "hero_motocorp", "royal_enfield"),
                provenance = KnowledgeSourceProvenance.VERIFIED_OEM
            ),
            VehicleWarningSymbol(
                id = "sym_ebd_brake_force",
                symbolIconKey = "abs_warning",
                title = "EBD / Electronic Brakeforce Distribution Fault",
                hindiTitle = "EBD ब्रेकिंग सिस्टम खराबी",
                categoryLabel = "ABS, EBD & ESP",
                vehicleCategories = listOf(VehicleCategoryType.CAR, VehicleCategoryType.TRUCK),
                indicatorColorName = "RED",
                severity = "CRITICAL",
                meaning = "Both ABS and Brake warning lamps glow together indicating EBD rear brake proportioning is offline — rear wheels may lock on hard braking.",
                possibleCauses = listOf("Dual wheel speed sensor failure", "ABS hydraulic control unit (HCU) pump or fuse failure", "Low brake fluid triggering EBD safety fallback"),
                troubleshootingSteps = listOf("Check brake fluid reservoir MAX/MIN mark first", "Scan ABS/ESP module for C-codes and battery charging voltage"),
                solutionSummary = "Drive slowly at low speed directly to a brake service bay; avoid emergency hard braking.",
                relatedDtcCodes = listOf("C0035", "C0040", "C0035-ABS"),
                manufacturerIds = listOf("maruti_suzuki", "hyundai_india", "kia_india", "tata_motors", "mahindra", "toyota_india"),
                provenance = KnowledgeSourceProvenance.VERIFIED_OEM
            )
        )

        return (bridged + specializedAdditions).distinctBy { it.id }
    }

    private fun relatedDtcsForSymbol(symbolId: String): List<String> = when (symbolId) {
        "check_engine_mil" -> listOf("P0193", "P0400", "P0299", "P0122-FI")
        "abs_warning" -> listOf("C0035", "C0040", "C0035-ABS")
        "esc_traction" -> listOf("C0035", "U0121")
        "battery_charging" -> listOf("P0562", "P0AA6-EV")
        "dpf_filter" -> listOf("SPN-3251", "P2002")
        "adblue_def" -> listOf("SPN-4364", "P20EE")
        "airbag_srs" -> listOf("B0001", "B1000")
        "transmission_temp" -> listOf("P0700", "U0101")
        else -> emptyList()
    }
}
