package com.techvehicle.app.data.catalog

import com.techvehicle.app.R
import com.techvehicle.app.data.model.EngineFocusSystem
import com.techvehicle.app.data.model.FieldEngineer
import com.techvehicle.app.data.model.HomeServiceItem
import com.techvehicle.app.data.model.MarketplaceOffer
import com.techvehicle.app.data.model.NearbyProviderType
import com.techvehicle.app.data.model.NearbyServiceProvider
import com.techvehicle.app.data.model.PhotoPresetComponent
import com.techvehicle.app.data.model.SparePartItem
import com.techvehicle.app.data.model.TechnicalManual
import com.techvehicle.app.data.model.VideoMasterclass
import com.techvehicle.app.location.DistanceCalculator

object MarketplaceAndLibraryData {

    val sparePartsCatalog: List<SparePartItem> = listOf(
        SparePartItem(
            id = "part-jcb-mrv",
            partNumber = "JCB-25/222658",
            oemNumber = "25/222658",
            name = "JCB 250-Bar Main Hydraulic Relief Valve (MRV) Cartridge",
            category = "JCB",
            brand = "Parker / JCB Genuine",
            compatibleModels = "JCB 3DX, 3DX Super, 4DX Powershift, 3CX",
            description = "Factory-calibrated 250-bar main relief cartridge for main loader valve block. Eliminates boom lift drift and pump overheating.",
            warranty = "12 Months OEM",
            imageRes = R.drawable.img_part_jcb_mrv,
            offers = listOf(
                MarketplaceOffer("Boodmo", "Heavy Equipment Spares Hub", 15400, 250, "In Stock (2-4 Days)", true, "https://boodmo.com/search/25222658/"),
                MarketplaceOffer("IndiaMART", "Faridabad Hydraulics Corp", null, 0, "Request Live Wholesale Quote", true, "https://dir.indiamart.com/search.mp?ss=25%2F222658", "Direct OEM distributor"),
                MarketplaceOffer("Alibaba.com", "Parker Valve Supplier", 11800, 1900, "Lead Time 8 Days", false, "https://www.alibaba.com/trade/search?SearchText=25/222658")
            )
        ),
        SparePartItem(
            id = "part-jcb-mecu",
            partNumber = "JCB-728/35700",
            oemNumber = "728/35700",
            name = "JCB Machine Electronic Control Unit (MECU) Controller",
            category = "JCB",
            brand = "JCB Electronics",
            compatibleModels = "JCB 3DX EcoXcellence, 4DX Powershift, Stage V",
            description = "Sealed IP67 machine control module managing powershift solenoids, J1939 telemetry, and safety interlocks.",
            warranty = "12 Months",
            imageRes = R.drawable.img_part_jcb_mecu,
            offers = listOf(
                MarketplaceOffer("Boodmo", "Authorized Heavy Electricals", 28900, 0, "Available on Order (4 Days)", true, "https://boodmo.com/search/72835700/"),
                MarketplaceOffer("IndiaMART", "Delhi Earthmover Electronics", null, 0, "Contact Verified Supplier", true, "https://dir.indiamart.com/search.mp?ss=JCB+MECU+728%2F35700")
            )
        ),
        SparePartItem(
            id = "part-car-turbo",
            partNumber = "GAR-821719",
            oemNumber = "0445110273 / GT1752V",
            name = "Garrett VGT Turbocharger & Bosch CRDi Injector Assembly",
            category = "CAR",
            brand = "Garrett / Bosch OEM",
            compatibleModels = "Mahindra Scorpio-N, XUV700, Thar 2.2 mHawk & Hyundai 1.5 CRDi",
            description = "Balanced Variable Geometry Turbocharger core and calibrated common rail fuel delivery kit solving P0299 & P0300 faults.",
            warranty = "12 Months",
            imageRes = R.drawable.img_part_turbo,
            offers = listOf(
                MarketplaceOffer("Boodmo", "Bosch & Garrett India Partner", 22450, 0, "In Stock (Dispatch 24h)", true, "https://boodmo.com/search/0445110273/"),
                MarketplaceOffer("Autozilla", "Autozilla B2B Procurement", 21900, 180, "In Stock", true, "https://autozilla.com"),
                MarketplaceOffer("Amazon India", "AutoHub Prime Retail", 23600, 0, "Prime Tomorrow", false, "https://www.amazon.in/s?k=0445110273")
            )
        ),
        SparePartItem(
            id = "part-ev-pack",
            partNumber = "TE-EV200AAANA",
            oemNumber = "TE-EV200AAANA",
            name = "EV High-Voltage 500A Contactor & IMD Isolation Sensor Kit",
            category = "EV",
            brand = "TE Connectivity / Bender",
            compatibleModels = "Tata Nexon EV Max, BYD Atto 3, MG ZS EV, Commercial EVs",
            description = "Hermetically sealed nitrogen-filled 1000V DC main battery contactor paired with continuous chassis isolation monitoring.",
            warranty = "24 Months",
            imageRes = R.drawable.img_part_ev_battery,
            offers = listOf(
                MarketplaceOffer("Autozilla", "EV Powertrain Components India", 19800, 0, "In Stock", true, "https://autozilla.com"),
                MarketplaceOffer("Amazon India", "Industrial EV Supplies", 21200, 0, "3-5 Days Delivery", false, "https://www.amazon.in/s?k=TE+EV200AAANA"),
                MarketplaceOffer("Alibaba.com", "HV Relay Factory Direct", 15900, 1600, "7 Days Air Freight", true, "https://www.alibaba.com/trade/search?SearchText=EV200AAANA")
            )
        ),
        SparePartItem(
            id = "part-tractor-cyl",
            partNumber = "HYD-LIFT-575",
            oemNumber = "007202362C91",
            name = "Heavy-Duty Hydraulic 3-Point Lift Cylinder & Polyurethane Seal Kit",
            category = "CONSUMABLES",
            brand = "Mahindra / Wipro Hydraulics",
            compatibleModels = "Mahindra 575 DI, John Deere 5050D, JCB Stabilizer Rams",
            description = "Precision honed chromed hydraulic ram assembly with high-temperature double-lip wiper and piston seals.",
            warranty = "12 Months",
            imageRes = R.drawable.img_part_tractor_cyl,
            offers = listOf(
                MarketplaceOffer("Boodmo", "Agri & Earthmover Hydraulics", 7850, 200, "In Stock", true, "https://boodmo.com/search/007202362C91/"),
                MarketplaceOffer("IndiaMART", "Ludhiana Hydraulic Cylinders", null, 0, "Wholesale Quote Available", true, "https://dir.indiamart.com/search.mp?ss=Tractor+Hydraulic+Lift+Cylinder")
            )
        )
    )

    val technicalManuals: List<TechnicalManual> = listOf(
        TechnicalManual(
            id = "doc-heavy-jcb-stagev-25p",
            title = "JCB Stage V — SPN/FMI to DTC Listing Master Manual (P762 & P763)",
            category = "Heavy Machinery",
            docType = "DTC Guide",
            description = "Official OEM Stage V diagnostic directory with SAE J1939 SPN/FMI cross-references and ECU Source Addresses (Engine 0x00, MECU 0x27, DCU 0x3D, Trans 0x03).",
            modelCoverage = "JCB 3DX, 4DX Powershift, 3CX, 4CX Stage V & EcoMAX",
            fileSize = "14.8 MB",
            pages = 25,
            securityClassification = "Protected Master Asset",
            keyPinoutsAndSpecs = listOf(
                "Engine ECM Source Address: 0x00 | Machine ECU (MECU): 0x27 | DEF DCU: 0x3D",
                "J1939 Diagnostic Connector: Pin C = CAN-High (Yellow), Pin D = CAN-Low (Green), Resistance = 60 Ohm",
                "Rail Pressure Sensor 3-Pin: Pin 1 = GND, Pin 2 = Signal (0.5V idle / 4.5V max), Pin 3 = 5.0V Ref"
            ),
            safetyNotes = listOf("Wait 120 seconds after key-OFF for DEF dosing line purge before disconnecting battery isolator.")
        ),
        TechnicalManual(
            id = "doc-heavy-jcb-hyd-48p",
            title = "JCB 3DX & 4DX Complete Hydraulic Flow Schematics & Valve Block Pinouts",
            category = "Heavy Machinery",
            docType = "Hydraulics",
            description = "Factory hydraulic circuit blueprints covering Parker 250-bar main relief valve (MRV), loader float circuits, and auxiliary rock-breaker pilot pressures.",
            modelCoverage = "JCB 3DX Super, 3DX Plus, 4DX Powershift",
            fileSize = "14.2 MB",
            pages = 48,
            securityClassification = "Confidential - Workshop Only",
            keyPinoutsAndSpecs = listOf(
                "Main Relief Valve (MRV): 250 ± 5 Bar @ 1500 RPM warm ISO VG 46 oil (50°C)",
                "Boom Raise Auxiliary Relief (ARV): 280 Bar | Dipper Crowd ARV: 260 Bar | Rock Breaker: 180 Bar",
                "Unloader Valve Cut-Out Pressure: 207 ± 5 Bar"
            ),
            safetyNotes = listOf("Relieve trapped accumulator & boom cylinder pressure completely before cracking test port plugs.")
        ),
        TechnicalManual(
            id = "doc-auto-ecomax-wiring-36p",
            title = "Automotive & ECU — 94-Pin Engine Wiring Harness & Pinout Blueprint",
            category = "Automotive & ECU",
            docType = "Wiring",
            description = "Connector pinout diagrams for Bosch EDC17 & Delphi DCM 94-pin engine harness, CKP/CMP Hall sensors, and piezo injector high-side drivers.",
            modelCoverage = "Bosch EDC17C55 / MD1 & Delphi DCM Common Rail Systems",
            fileSize = "8.7 MB",
            pages = 36,
            securityClassification = "Workshop Reference",
            keyPinoutsAndSpecs = listOf(
                "ECU Connector K-Pin 1, 3, 5 = Main Power 12V | Pin 2, 4, 6 = Power Ground (< 0.1 Ohm)",
                "OBD-II DLC: Pin 6 = CAN-H (2.6-3.5V), Pin 14 = CAN-L (1.5-2.4V), Pin 16 = Battery B+",
                "Piezo Injector Isolation: > 10 MOhm from pin to injector body"
            ),
            safetyNotes = listOf("Never disconnect piezo injector plugs with engine running — 140V boost stage shock risk.")
        ),
        TechnicalManual(
            id = "doc-elec-motor-vfd-32p",
            title = "EV & Electrical Machines — PMSM Traction Stator &HV Inverter Testing",
            category = "Electrical Machines",
            docType = "Service Manual",
            description = "Phase-to-phase milliohm winding checks, 1000V insulation megohmmeter procedures, resolver excitation waveforms, and IGBT gate checks.",
            modelCoverage = "EV PMSM Motors (Tata Ziptron, BYD) & Industrial 3-Phase Drives",
            fileSize = "10.4 MB",
            pages = 32,
            securityClassification = "Protected Master Asset",
            keyPinoutsAndSpecs = listOf(
                "Stator U-V, V-W, W-U Phase Balance: Within ± 2% milliohms",
                "Stator Winding to Motor Housing @ 500V DC Megger: > 100 MOhm",
                "HV Pre-charge Completion Threshold: > 90% of pack voltage within 450 ms"
            ),
            safetyNotes = listOf("Verify 0.0V DC across inverter bus capacitors after pulling MSD and waiting 10 minutes.")
        ),
        TechnicalManual(
            id = "doc-tools-oscilloscope-28p",
            title = "Tools & Test Equipment — Digital Oscilloscope & Fluke Multimeter Field Guide",
            category = "Tools & Test Equipment",
            docType = "Pinout Charts",
            description = "10X probe compensation, CAN bus differential eye-pattern triggering, parasitic sleep-draw millivolt drop tables, and clamp amp diagnostics.",
            modelCoverage = "Fluke 87V, PicoScope 4425A, Hantek Workshop Scopes",
            fileSize = "7.5 MB",
            pages = 28,
            securityClassification = "Field Technician Standard",
            keyPinoutsAndSpecs = listOf(
                "Mini ATM Fuse Millivolt Drop: 0.5 mV across 10A fuse ≈ 65 mA parasitic draw",
                "Relative Compression Cranking Current: Equal peak waveforms across all 4 cylinders (140-180A)"
            ),
            safetyNotes = listOf("Always connect oscilloscope ground clip to battery negative, never to high-side PWM circuits.")
        )
    )

    val videoMasterclasses: List<VideoMasterclass> = listOf(
        VideoMasterclass(
            videoId = "tv-vid-1",
            youtubeId = "F4F_fZl5McQ",
            title = "JCB Stage V / CEV-V Engine Sensors, DPF & ECU Wiring Masterclass",
            description = "Complete walkthrough of JCB Stage V diesel aftertreatment sensors, DPF pressure lines, and J1939 fault tracing.",
            category = "JCB",
            duration = "22:15",
            views = "48K views",
            playlistTitle = "JCB Stage 5 or CEV-V Masterclass"
        ),
        VideoMasterclass(
            videoId = "tv-vid-2",
            youtubeId = "T_wIdPqsChM",
            title = "JCB Sensor DTC Code Troubleshooting: Rail Pressure P0193 & Throttle P2100",
            description = "Live multimeter pinout measurements on TMAP, Fuel Temp P0183, Rail Pressure, and electronic foot throttle.",
            category = "SENSORS",
            duration = "19:40",
            views = "62K views",
            playlistTitle = "JCB Sensor DTC Code Troubleshooting"
        ),
        VideoMasterclass(
            videoId = "tv-vid-3",
            youtubeId = "vf-LzP-hYQw",
            title = "Common Rail Diesel Injector Replacement, Backleak Test & Calibration",
            description = "Step-by-step BS4/BS6 CRDi injector puller technique, copper washer seating, and return flow balancing.",
            category = "ENGINE",
            duration = "16:28",
            views = "91K views",
            playlistTitle = "Injector Replacement Masterclass"
        ),
        VideoMasterclass(
            videoId = "tv-vid-4",
            youtubeId = "BiVTr5WWE6s",
            title = "Engine Sensors in Full Detail: TPS, MAP, MAF, O2, CKP & Coolant NTC",
            description = "5V reference circuits, pull-up resistor voltage dividers, and live scanner waveform interpretation.",
            category = "SENSORS",
            duration = "27:05",
            views = "115K views",
            playlistTitle = "Sensors of Engine in Full Details"
        ),
        VideoMasterclass(
            videoId = "tv-vid-5",
            youtubeId = "QWlLYj2In6Q",
            title = "ABS / ESC Hydraulic Modulator & Solenoid Block Complete Teardown",
            description = "Inside look at automotive pump motors, accumulator plungers, solenoid coils, and PCB solder joints.",
            category = "TEARDOWN",
            duration = "14:52",
            views = "39K views",
            playlistTitle = "Automotive Parts Teardown"
        )
    )

    val fieldEngineers: List<FieldEngineer> = listOf(
        FieldEngineer(
            id = "eng-1",
            name = "Rajesh Sharma",
            role = "Senior JCB & 250-Bar Hydraulic Specialist",
            specialties = listOf("MRV Pressure Tuning", "JCB 3DX/4DX", "Tandem Gear Pumps"),
            rating = 4.9,
            reviewCount = 148,
            zoneName = "Navi Mumbai & Panvel MIDC Hub",
            distanceKm = 3.8,
            phoneNumber = "+919876543210",
            available = true,
            verified = true,
            latitude = 19.0330,
            longitude = 73.0297,
            area = "Kalamboli / Panvel MIDC",
            city = "Navi Mumbai",
            state = "Maharashtra",
            pinCode = "410218"
        ),
        FieldEngineer(
            id = "eng-2",
            name = "Amit Patel",
            role = "Master EV High-Voltage & ECU Diagnostician",
            specialties = listOf("EV HV Isolation (P0AA6)", "CAN-Bus Oscilloscope", "Bosch EDC17"),
            rating = 4.8,
            reviewCount = 112,
            zoneName = "Mumbai Western & Thane Auto Cluster",
            distanceKm = 6.4,
            phoneNumber = "+919820112233",
            available = true,
            verified = true,
            latitude = 19.1136,
            longitude = 72.8697,
            area = "Andheri East MIDC",
            city = "Mumbai",
            state = "Maharashtra",
            pinCode = "400093"
        ),
        FieldEngineer(
            id = "eng-3",
            name = "Suresh Vishwakarma",
            role = "CRDi Fuel Injection & BS6 DPF Specialist",
            specialties = listOf("Piezo Injectors", "VGT Turbo Overhaul", "J1939 DPF Regen"),
            rating = 4.8,
            reviewCount = 94,
            zoneName = "Pune Chakan & Pimpri Auto Corridor",
            distanceKm = 10.2,
            phoneNumber = "+919890445566",
            available = true,
            verified = true,
            latitude = 18.7606,
            longitude = 73.8636,
            area = "Chakan MIDC Phase II",
            city = "Pune",
            state = "Maharashtra",
            pinCode = "410501"
        ),
        FieldEngineer(
            id = "eng-4",
            name = "Vikramaditya Singh",
            role = "JCB Stage V & Commercial J1939 Field Engineer",
            specialties = listOf("SCR / AdBlue Dosing", "CEV-V Engine", "MECU Harness"),
            rating = 4.9,
            reviewCount = 136,
            zoneName = "Delhi NCR & Faridabad NIT Auto Zone",
            distanceKm = 5.1,
            phoneNumber = "+919811223344",
            available = true,
            verified = true,
            latitude = 28.4089,
            longitude = 77.3178,
            area = "Sector 24 Industrial Area",
            city = "Faridabad",
            state = "Haryana",
            pinCode = "121005"
        ),
        FieldEngineer(
            id = "eng-5",
            name = "Karthik Gowda",
            role = "EV BMS & Heavy Earthmover Diagnostics Lead",
            specialties = listOf("800V Battery Packs", "JCB Hyd Pump", "ABS / ESC Calib"),
            rating = 4.9,
            reviewCount = 87,
            zoneName = "Bengaluru Peenya Industrial Corridor",
            distanceKm = 4.2,
            phoneNumber = "+919845112299",
            available = true,
            verified = true,
            latitude = 13.0285,
            longitude = 77.5197,
            area = "Peenya Stage II",
            city = "Bengaluru",
            state = "Karnataka",
            pinCode = "560058"
        )
    )

    val nearbyProviders: List<NearbyServiceProvider> = listOf(
        // Mechanics
        NearbyServiceProvider(
            id = "prov-mech-mumbai-1",
            name = "Rajesh Hydraulic & JCB Mobile Van",
            providerType = NearbyProviderType.MECHANIC,
            specialtyRole = "250-Bar MRV & Backhoe Breakdown Specialist",
            specialties = listOf("JCB 3DX/4DX", "MRV Relief Valve", "Emergency Field Van"),
            address = "Plot 14, Panvel-Sion Expressway, Kalamboli",
            area = "Kalamboli MIDC",
            city = "Navi Mumbai",
            state = "Maharashtra",
            pinCode = "410218",
            latitude = 19.0330,
            longitude = 73.0297,
            rating = 4.9,
            reviewCount = 148,
            phoneNumber = "+919876543210",
            isOpen24x7 = true,
            verified = true
        ),
        NearbyServiceProvider(
            id = "prov-mech-andheri-2",
            name = "Amit Patel EV & ECU Mobile Diagnostics",
            providerType = NearbyProviderType.MECHANIC,
            specialtyRole = "High-Voltage EV & Bosch EDC17 Technician",
            specialties = listOf("EV HV Isolation", "CAN-Bus Scope", "OBD-II Fault Tracing"),
            address = "Unit 7, Marol Co-op Industrial Estate, Andheri East",
            area = "Andheri East",
            city = "Mumbai",
            state = "Maharashtra",
            pinCode = "400059",
            latitude = 19.1136,
            longitude = 72.8697,
            rating = 4.8,
            reviewCount = 112,
            phoneNumber = "+919820112233",
            isOpen24x7 = false,
            verified = true
        ),
        NearbyServiceProvider(
            id = "prov-mech-pune-3",
            name = "Suresh CRDi & J1939 Breakdown Unit",
            providerType = NearbyProviderType.MECHANIC,
            specialtyRole = "CRDi Injector & DPF Regeneration Technician",
            specialties = listOf("Bosch CRDi", "VGT Turbo", "BS6 DPF Regen"),
            address = "Gate 22, Mahalunge Chakan MIDC Road",
            area = "Chakan MIDC",
            city = "Pune",
            state = "Maharashtra",
            pinCode = "410501",
            latitude = 18.7606,
            longitude = 73.8636,
            rating = 4.8,
            reviewCount = 94,
            phoneNumber = "+919890445566",
            isOpen24x7 = true,
            verified = true
        ),
        NearbyServiceProvider(
            id = "prov-mech-delhi-4",
            name = "Vikram Heavy Earthmover Field Unit",
            providerType = NearbyProviderType.MECHANIC,
            specialtyRole = "JCB Stage V & Commercial Truck Diagnostician",
            specialties = listOf("SCR AdBlue", "CEV-V Engine", "Hydraulic Pumps"),
            address = "B-42, Sector 24 NIT Industrial Estate",
            area = "Sector 24 NIT",
            city = "Faridabad",
            state = "Haryana",
            pinCode = "121005",
            latitude = 28.4089,
            longitude = 77.3178,
            rating = 4.9,
            reviewCount = 136,
            phoneNumber = "+919811223344",
            isOpen24x7 = true,
            verified = true
        ),
        NearbyServiceProvider(
            id = "prov-mech-blr-5",
            name = "Karthik Peenya EV & Hydraulics Mobile Tech",
            providerType = NearbyProviderType.MECHANIC,
            specialtyRole = "EV Battery BMS & Earthmover Field Specialist",
            specialties = listOf("400V/800V BMS", "JCB Valves", "ABS Calibration"),
            address = "4th Cross, Peenya Industrial Area Stage II",
            area = "Peenya Stage II",
            city = "Bengaluru",
            state = "Karnataka",
            pinCode = "560058",
            latitude = 13.0285,
            longitude = 77.5197,
            rating = 4.9,
            reviewCount = 87,
            phoneNumber = "+919845112299",
            isOpen24x7 = false,
            verified = true
        ),
        // Garages / Workshops
        NearbyServiceProvider(
            id = "prov-garage-mumbai-1",
            name = "Kurla Heavy Diesel & OBD-II Multi-Bay Garage",
            providerType = NearbyProviderType.GARAGE,
            specialtyRole = "Authorized Car OBD-II, CRDi & Commercial Truck Garage",
            specialties = listOf("Full OBD-II Scan", "Turbo & Injector Bench", "Wheel Alignment"),
            address = "LBS Marg, Near Phoenix Marketcity Gate 4, Kurla West",
            area = "Kurla West",
            city = "Mumbai",
            state = "Maharashtra",
            pinCode = "400070",
            latitude = 19.0868,
            longitude = 72.8886,
            rating = 4.7,
            reviewCount = 219,
            phoneNumber = "+919821556677",
            isOpen24x7 = false,
            verified = true
        ),
        NearbyServiceProvider(
            id = "prov-garage-panvel-2",
            name = "Shri Ganesh Earthmovers & Hydraulic Workshop",
            providerType = NearbyProviderType.GARAGE,
            specialtyRole = "JCB 3DX / 4DX Overhaul & Hydraulic Pressure Yard",
            specialties = listOf("MRV Flow Bench", "Cylinder Honing", "Powershift Gearbox"),
            address = "Sector 1, Steel Market Link Road, Kalamboli",
            area = "Kalamboli",
            city = "Navi Mumbai",
            state = "Maharashtra",
            pinCode = "410218",
            latitude = 19.0265,
            longitude = 73.1022,
            rating = 4.8,
            reviewCount = 175,
            phoneNumber = "+919867889900",
            isOpen24x7 = true,
            verified = true
        ),
        NearbyServiceProvider(
            id = "prov-garage-pune-3",
            name = "Deccan Auto & EV Precision Service Bay",
            providerType = NearbyProviderType.GARAGE,
            specialtyRole = "EV High-Voltage Isolation & BS6 Engine Garage",
            specialties = listOf("EV Thermal Cooling", "DSG / Automatic Transmission", "DPF Cleaning"),
            address = "Spine Road, Bhosari MIDC Sector 7, Pimpri-Chinchwad",
            area = "Bhosari MIDC",
            city = "Pune",
            state = "Maharashtra",
            pinCode = "411026",
            latitude = 18.6345,
            longitude = 73.8412,
            rating = 4.8,
            reviewCount = 164,
            phoneNumber = "+919822334455",
            isOpen24x7 = false,
            verified = true
        ),
        NearbyServiceProvider(
            id = "prov-garage-delhi-4",
            name = "NCR Apex Bosch & Earthmover Care Center",
            providerType = NearbyProviderType.GARAGE,
            specialtyRole = "Common Rail Fuel Lab & JCB Hydraulic Bay",
            specialties = listOf("CRDi Injector Calibration", "JCB Stage V", "ECU Flashing"),
            address = "Mathura Road, Mujesar More, Sector 24",
            area = "Mujesar",
            city = "Faridabad",
            state = "Haryana",
            pinCode = "121005",
            latitude = 28.3962,
            longitude = 77.3119,
            rating = 4.7,
            reviewCount = 205,
            phoneNumber = "+919810998877",
            isOpen24x7 = true,
            verified = true
        ),
        NearbyServiceProvider(
            id = "prov-garage-blr-5",
            name = "Namma EV & Commercial Fleet Service Hub",
            providerType = NearbyProviderType.GARAGE,
            specialtyRole = "HV Inverter Test Bay & Commercial Diesel Garage",
            specialties = listOf("HV Contactor Swap", "CAN Eye-Pattern Test", "J1939 Fleet PM"),
            address = "Tumkur Road, Near Yeshwanthpur Metro, Peenya",
            area = "Yeshwanthpur / Peenya",
            city = "Bengaluru",
            state = "Karnataka",
            pinCode = "560022",
            latitude = 13.0250,
            longitude = 77.5340,
            rating = 4.9,
            reviewCount = 143,
            phoneNumber = "+919845667788",
            isOpen24x7 = false,
            verified = true
        ),
        // Spare-Parts Shops
        NearbyServiceProvider(
            id = "prov-parts-mumbai-1",
            name = "Opera House Genuine Auto & Bosch Spares Depot",
            providerType = NearbyProviderType.SPARE_PARTS,
            specialtyRole = "Car OEM Filters, Sensors, Garrett Turbo & CRDi Injectors",
            specialties = listOf("Bosch CRDi Parts", "OBD Sensors", "OEM Brake & Clutch"),
            address = "Shop 18, Charni Road East, Opera House Auto Market",
            area = "Opera House",
            city = "Mumbai",
            state = "Maharashtra",
            pinCode = "400004",
            latitude = 18.9553,
            longitude = 72.8165,
            rating = 4.8,
            reviewCount = 312,
            phoneNumber = "+919820776655",
            isOpen24x7 = false,
            verified = true
        ),
        NearbyServiceProvider(
            id = "prov-parts-panvel-2",
            name = "Konkan Earthmover & JCB OEM Counter",
            providerType = NearbyProviderType.SPARE_PARTS,
            specialtyRole = "JCB 25/222658 MRV Cartridges, MECU & Seal Kits",
            specialties = listOf("JCB 3DX/4DX Spares", "Parker Relief Valves", "Hydraulic Hoses"),
            address = "Gala 9, Transport Nagar, Old Mumbai-Pune Hwy, Panvel",
            area = "Panvel Transport Nagar",
            city = "Navi Mumbai",
            state = "Maharashtra",
            pinCode = "410206",
            latitude = 18.9894,
            longitude = 73.1175,
            rating = 4.9,
            reviewCount = 188,
            phoneNumber = "+919833221100",
            isOpen24x7 = true,
            verified = true
        ),
        NearbyServiceProvider(
            id = "prov-parts-pune-3",
            name = "Chakan Industrial Hydraulics & EV Components",
            providerType = NearbyProviderType.SPARE_PARTS,
            specialtyRole = "HV Contactors, Earthmover Seals & BS6 Aftertreatment",
            specialties = listOf("TE HV Contactors", "JCB Pins & Bushes", "DPF Pressure Sensors"),
            address = "Talegaon-Chakan Road, Near Nanekarwadi Chowk",
            area = "Nanekarwadi",
            city = "Pune",
            state = "Maharashtra",
            pinCode = "410501",
            latitude = 18.7540,
            longitude = 73.8510,
            rating = 4.8,
            reviewCount = 127,
            phoneNumber = "+919823445511",
            isOpen24x7 = false,
            verified = true
        ),
        NearbyServiceProvider(
            id = "prov-parts-delhi-4",
            name = "Kashmere Gate & Faridabad Hydraulic Spares House",
            providerType = NearbyProviderType.SPARE_PARTS,
            specialtyRole = "Wholesale JCB, Tata Prima & Mahindra CRDi Spares",
            specialties = listOf("JCB Genuine Kits", "Bosch Piezo Injectors", "HV Relays"),
            address = "Plot 108, Bata Chowk Auto Parts Market, NIT",
            area = "Bata Chowk",
            city = "Faridabad",
            state = "Haryana",
            pinCode = "121001",
            latitude = 28.3849,
            longitude = 77.3134,
            rating = 4.7,
            reviewCount = 260,
            phoneNumber = "+919811554433",
            isOpen24x7 = false,
            verified = true
        ),
        NearbyServiceProvider(
            id = "prov-parts-blr-5",
            name = "JC Road & Peenya EV + Diesel OEM Spares",
            providerType = NearbyProviderType.SPARE_PARTS,
            specialtyRole = "OEM Auto Electronics, JCB Solenoids & EV Relays",
            specialties = listOf("Bender IMD Sensors", "JCB Solenoid Coils", "ECU Connectors"),
            address = "2nd Main Road, Peenya Industrial Estate",
            area = "Peenya",
            city = "Bengaluru",
            state = "Karnataka",
            pinCode = "560058",
            latitude = 13.0312,
            longitude = 77.5234,
            rating = 4.8,
            reviewCount = 154,
            phoneNumber = "+919844887766",
            isOpen24x7 = false,
            verified = true
        )
    )

    fun sortedEngineersForLocation(
        userLat: Double,
        userLng: Double
    ): List<FieldEngineer> {
        return fieldEngineers
            .map { engineer ->
                val computedDistance = DistanceCalculator.calculateDistanceKm(
                    startLat = userLat,
                    startLng = userLng,
                    endLat = engineer.latitude,
                    endLng = engineer.longitude
                )
                engineer.copy(distanceKm = computedDistance)
            }
            .sortedBy { it.distanceKm }
    }

    fun sortedProvidersForLocation(
        userLat: Double,
        userLng: Double,
        typeFilter: NearbyProviderType? = null
    ): List<NearbyServiceProvider> {
        return nearbyProviders
            .asSequence()
            .filter { typeFilter == null || it.providerType == typeFilter }
            .map { provider ->
                val computedDistance = DistanceCalculator.calculateDistanceKm(
                    startLat = userLat,
                    startLng = userLng,
                    endLat = provider.latitude,
                    endLng = provider.longitude
                )
                provider.copy(distanceKm = computedDistance)
            }
            .sortedBy { it.distanceKm }
            .toList()
    }

    val homeRepairServices: List<HomeServiceItem> = listOf(
        HomeServiceItem(
            id = "hs-elec-mcb",
            name = "Short Circuit & Tripping MCB / Earth Leakage Repair",
            category = "ELECTRICAL",
            categoryLabel = "Electrical & Power",
            shortDesc = "Megger insulation check, thermal terminal scan, phase load balancing & MCB replacement.",
            estimatedCostRange = "₹349 – ₹799",
            turnaroundTime = "45 – 90 mins",
            warrantyDays = 60,
            inclusions = listOf("1000V Megger insulation test", "Distribution board lug torque", "Earth-neutral voltage check"),
            emergencyAvailable = true
        ),
        HomeServiceItem(
            id = "hs-inverter",
            name = "Home Inverter & Tubular Battery Diagnostic Service",
            category = "ELECTRICAL",
            categoryLabel = "Electrical & Power",
            shortDesc = "Fix low backup time, charging relay faults, cell specific gravity & terminal sulfation.",
            estimatedCostRange = "₹399 – ₹899",
            turnaroundTime = "60 – 90 mins",
            warrantyDays = 90,
            inclusions = listOf("6-cell hydrometer gravity test", "DC clamp charging current check", "Anti-corrosion terminal coat"),
            emergencyAvailable = false
        ),
        HomeServiceItem(
            id = "hs-hvac-jet",
            name = "Split / Inverter AC Foam Jet Wash & PCB Check",
            category = "HVAC",
            categoryLabel = "AC & Cooling",
            shortDesc = "High-pressure coil cleaning, R32/R410A subcooling pressure check & IPM error diagnosis.",
            estimatedCostRange = "₹499 – ₹999",
            turnaroundTime = "60 mins",
            warrantyDays = 45,
            inclusions = listOf("Indoor + outdoor coil jet wash", "Drain pan flush", "Compressor amp draw check"),
            emergencyAvailable = true
        ),
        HomeServiceItem(
            id = "hs-plumb-leak",
            name = "Concealed Pipe Leak & Pressure Booster Pump Fix",
            category = "PLUMBING",
            categoryLabel = "Plumbing & Pumps",
            shortDesc = "Pressure gauge leak isolation, NRV valve replacement, geyser safety valve & pump seal repair.",
            estimatedCostRange = "₹299 – ₹749",
            turnaroundTime = "60 – 120 mins",
            warrantyDays = 30,
            inclusions = listOf("Hydrostatic line check", "Pump capacitor & mechanical seal inspection"),
            emergencyAvailable = true
        ),
        HomeServiceItem(
            id = "hs-solar-gen",
            name = "Silent Diesel Generator & Rooftop Solar Inverter Check",
            category = "GENERATOR_SOLAR",
            categoryLabel = "Solar & Genset",
            shortDesc = "AVR voltage calibration, fuel solenoid check, and solar MPPT string open-circuit testing.",
            estimatedCostRange = "₹699 – ₹1,499",
            turnaroundTime = "90 – 150 mins",
            warrantyDays = 90,
            inclusions = listOf("AVR 230V/50Hz frequency calibration", "Solar DC string Voc/Isc test"),
            emergencyAvailable = true
        )
    )

    val photoScanPresets: List<PhotoPresetComponent> = listOf(
        PhotoPresetComponent(
            id = "preset-jcb-mrv",
            title = "JCB 250-Bar Main Relief Valve",
            machineCategory = "JCB Backhoe Hydraulics",
            componentName = "Parker Main Relief Valve (MRV) Cartridge",
            drawableRes = R.drawable.img_part_jcb_mrv,
            defaultDefectSummary = "Extruded Viton pilot O-ring and pitted conical poppet seat causing 65-bar pressure drop under load.",
            severity = "HIGH",
            inspectionChecklist = listOf(
                "Measure stall pressure at test port (Target: 250 ± 5 Bar @ 1500 RPM)",
                "Inspect backup PTFE ring and Viton O-ring on cartridge nose",
                "Check pilot strainer mesh for metallic debris"
            ),
            relatedDtc = "JCB-2001",
            replacementOemPart = "JCB 25/222658"
        ),
        PhotoPresetComponent(
            id = "preset-car-turbo",
            title = "VGT Turbocharger Core",
            machineCategory = "CRDi Diesel SUV",
            componentName = "Garrett Variable Geometry Turbocharger (VGT)",
            drawableRes = R.drawable.img_part_turbo,
            defaultDefectSummary = "Oil coking around compressor seal plate and soot-jammed unison ring vanes causing underboost.",
            severity = "MEDIUM",
            inspectionChecklist = listOf(
                "Check turbine shaft radial & axial play with dial gauge (< 0.08 mm axial)",
                "Verify oil return drain tube is clear of carbon sludge",
                "Actuate VGT lever for smooth 14 mm full stroke"
            ),
            relatedDtc = "P0299",
            replacementOemPart = "Garrett GT1752V / 0445110273"
        ),
        PhotoPresetComponent(
            id = "preset-ev-pack",
            title = "EV High-Voltage Battery & Contactor",
            machineCategory = "Electric Vehicle (320V-400V)",
            componentName = "HV Battery Contactor & Busbar Distribution Box",
            drawableRes = R.drawable.img_part_ev_battery,
            defaultDefectSummary = "Moisture trace around orange HVIL connector collar reducing pack-to-chassis isolation resistance.",
            severity = "CRITICAL",
            inspectionChecklist = listOf(
                "Pull MSD disconnect and confirm 0.0V DC with CAT IV 1000V meter",
                "Perform 500V insulation megger test on HV+ and HV- to chassis (> 200 MOhm)",
                "Inspect pre-charge resistor (35-60 Ohm) for thermal cracking"
            ),
            relatedDtc = "P0AA6",
            replacementOemPart = "TE-EV200AAANA"
        ),
        PhotoPresetComponent(
            id = "preset-jcb-mecu",
            title = "JCB MECU Electronic Controller",
            machineCategory = "JCB Electrical & CAN",
            componentName = "JCB Machine Electronic Control Unit (728/35700)",
            drawableRes = R.drawable.img_part_jcb_mecu,
            defaultDefectSummary = "Green copper verdigris oxidation on Deutsch pin 14 & 27 causing intermittent FNR shuttle drop.",
            severity = "HIGH",
            inspectionChecklist = listOf(
                "Inspect silicone wire seals at rear of multi-pin connector",
                "Spray residue-free electronic contact cleaner and verify pin drag tension",
                "Confirm 60 Ohm J1939 CAN bus resistance across pins"
            ),
            relatedDtc = "JCB-SOL-04",
            replacementOemPart = "JCB 728/35700"
        )
    )

    val engineFocusSystems: List<EngineFocusSystem> = listOf(
        EngineFocusSystem(
            id = "auto",
            label = "Auto-Detect Engine Part",
            framingHint = "Center any engine bay component, hose, belt, valve, or sensor",
            defaultComponent = "Engine Bay Assembly (Multi-Point Visual Triage)",
            defaultIssues = listOf(
                "Inspect gasket seams and hose clamps for oil misting or dried coolant residue",
                "Check serpentine drive belt ribs and electrical connector locking tabs"
            ),
            defaultChecklist = listOf(
                "Verify 12V battery & charging output (13.8V - 14.4V loaded) with CAT III DMM",
                "Inspect intake boost pipes, breather hoses, and radiator neck for hairline splits",
                "Scan OBD-II / J1939 ECM for pending freeze-frame trouble codes"
            ),
            defaultDtc = "P0299",
            defaultPartQuery = "Turbocharger"
        ),
        EngineFocusSystem(
            id = "turbo_intake",
            label = "Turbo, Intercooler & EGR",
            framingHint = "Aim at compressor housing, VGT actuator rod, or intercooler charge pipe",
            defaultComponent = "Variable Geometry Turbocharger (VGT) & Charge Air Circuit",
            defaultIssues = listOf(
                "Oil misting around compressor outlet hose clamp indicating boost seal weep",
                "Soot buildup restricting VGT unison ring or EGR valve pintle travel"
            ),
            defaultChecklist = listOf(
                "Check turbine shaft radial & axial play with dial indicator (< 0.08 mm axial)",
                "Smoke-test intercooler and silicone charge hoses at 1.5 Bar regulated shop air",
                "Command VGT actuator 0-100% sweep and verify smooth 14 mm linkage stroke"
            ),
            defaultDtc = "P0299",
            defaultPartQuery = "Garrett VGT Turbocharger"
        ),
        EngineFocusSystem(
            id = "fuel_crdi",
            label = "Fuel Rail & CRDi Injectors",
            framingHint = "Aim at common rail gallery, injector return lines, or high-pressure pump",
            defaultComponent = "High-Pressure Common Rail (CRDi) Injector & Return Manifold",
            defaultIssues = listOf(
                "Diesel wetness or carbon black-death deposits around injector copper sealing washer",
                "Chafed braided leak-off return hose or oxidized 3-pin rail pressure sensor plug"
            ),
            defaultChecklist = listOf(
                "Compare live Rail Pressure PID at idle (Target: 260 - 320 Bar)",
                "Perform 2-minute graduated cylinder injector back-leakage balance test",
                "Inspect rail pressure sensor Pin 1 (GND), Pin 2 (Signal), Pin 3 (5.0V Ref)"
            ),
            defaultDtc = "P0087",
            defaultPartQuery = "Bosch CRDi Injector"
        ),
        EngineFocusSystem(
            id = "cooling_seals",
            label = "Cooling, Hoses & Oil Seals",
            framingHint = "Aim at radiator cap, thermostat housing, water pump weep hole, or valve cover",
            defaultComponent = "Engine Cooling Manifold & Elastomer Seal Assembly",
            defaultIssues = listOf(
                "Crystallized pink/green coolant crust around thermostat flange or hose barb",
                "Swollen radiator upper hose from oil contamination or thermal fatigue"
            ),
            defaultChecklist = listOf(
                "Pressure-test cooling system cold at 1.1 - 1.4 Bar for 10 minutes and monitor gauge drop",
                "Inspect water pump weep hole and timing cover seam with UV dye lamp",
                "Verify ECT sensor resistance curve and radiator fan relay engagement"
            ),
            defaultDtc = "P0118",
            defaultPartQuery = "Hydraulic Seal Kit"
        ),
        EngineFocusSystem(
            id = "belts_pulleys",
            label = "Belts, Tensioners & Mounts",
            framingHint = "Aim at serpentine belt ribs, idler pulley face, or harmonic balancer",
            defaultComponent = "Accessory Serpentine Drive Belt & Auto-Tensioner",
            defaultIssues = listOf(
                "Glazed EPDM belt ribs, edge fraying, or belt tracking off-center on tensioner pulley",
                "Rust dust around tensioner pivot bearing indicating internal grease loss"
            ),
            defaultChecklist = listOf(
                "Use EPDM belt groove depth gauge to check rib wear across 3 sections",
                "Spin idler and alternator decoupler pulleys by hand (belt off) for bearing roughness",
                "Check crankshaft harmonic balancer rubber isolator ring for separation"
            ),
            defaultDtc = "P0562",
            defaultPartQuery = "Garrett"
        ),
        EngineFocusSystem(
            id = "hydraulics_hv",
            label = "JCB Hydraulics & EV HV Bay",
            framingHint = "Aim at JCB 250-bar valve block, MECU harness, or EV orange HV enclosure",
            defaultComponent = "Heavy Hydraulic Valve Block / High-Voltage Junction Unit",
            defaultIssues = listOf(
                "Hydraulic oil weeping past O-ring boss or moisture ingress at multi-pin connector seal",
                "Thermal discoloration or loose strain-relief on high-load power termination"
            ),
            defaultChecklist = listOf(
                "JCB: Measure Main Relief Valve stall pressure (250 ± 5 Bar @ 1500 RPM)",
                "EV: Pull MSD service plug and verify 0.0V DC with CAT IV 1000V voltmeter before touching",
                "Verify 60 Ohm J1939 / CAN termination resistance across CAN-H and CAN-L"
            ),
            defaultDtc = "JCB-2001",
            defaultPartQuery = "25/222658"
        )
    )
}
