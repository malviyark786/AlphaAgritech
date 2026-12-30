package com.example.data.model

object SeedData {

    // All 28 Indian States + 8 Union Territories (36 total)
    val indianStates: List<String> = listOf(
        "Andaman & Nicobar Islands", "Andhra Pradesh", "Arunachal Pradesh", "Assam",
        "Bihar", "Chandigarh", "Chhattisgarh", "Dadra & Nagar Haveli and Daman & Diu",
        "Delhi", "Goa", "Gujarat", "Haryana", "Himachal Pradesh", "Jammu & Kashmir",
        "Jharkhand", "Karnataka", "Kerala", "Ladakh", "Lakshadweep", "Madhya Pradesh",
        "Maharashtra", "Manipur", "Meghalaya", "Mizoram", "Nagaland", "Odisha",
        "Puducherry", "Punjab", "Rajasthan", "Sikkim", "Tamil Nadu", "Telangana",
        "Tripura", "Uttar Pradesh", "Uttarakhand", "West Bengal"
    )

    // Pan-India Agricultural Hub Districts across all 36 States & UTs
    val districts: List<DistrictLocation> = listOf(
        DistrictLocation("Uttar Pradesh", "Lucknow", "लखनऊ", 26.8467, 80.9462),
        DistrictLocation("Uttar Pradesh", "Varanasi", "वाराणसी", 25.3176, 82.9739),
        DistrictLocation("Uttar Pradesh", "Meerut", "मेरठ", 28.9845, 77.7064),
        DistrictLocation("Uttar Pradesh", "Kanpur", "कानपुर", 26.4499, 80.3319),
        DistrictLocation("Uttar Pradesh", "Agra", "आगरा", 27.1767, 78.0081),
        DistrictLocation("Madhya Pradesh", "Indore", "इंदौर", 22.7196, 75.8577),
        DistrictLocation("Madhya Pradesh", "Bhopal", "भोपाल", 23.2599, 77.4126),
        DistrictLocation("Madhya Pradesh", "Sehore", "सीहोर", 23.2032, 77.0844),
        DistrictLocation("Madhya Pradesh", "Jabalpur", "जबलपुर", 23.1815, 79.9864),
        DistrictLocation("Maharashtra", "Nashik", "नासिक", 19.9975, 73.7898),
        DistrictLocation("Maharashtra", "Pune", "पुणे", 18.5204, 73.8567),
        DistrictLocation("Maharashtra", "Nagpur", "नागपुर", 21.1458, 79.0882),
        DistrictLocation("Maharashtra", "Kolhapur", "कोल्हापुर", 16.7050, 74.2433),
        DistrictLocation("Punjab", "Ludhiana", "लुधियाना", 30.9010, 75.8573),
        DistrictLocation("Punjab", "Amritsar", "अमृतसर", 31.6340, 74.8723),
        DistrictLocation("Punjab", "Bathinda", "बठिंडा", 30.2110, 74.9455),
        DistrictLocation("Haryana", "Karnal", "करनाल", 29.6857, 76.9905),
        DistrictLocation("Haryana", "Hisar", "हिसार", 29.1492, 75.7217),
        DistrictLocation("Rajasthan", "Jaipur", "जयपुर", 26.9124, 75.7873),
        DistrictLocation("Rajasthan", "Kota", "कोटा", 25.2138, 75.8648),
        DistrictLocation("Rajasthan", "Jodhpur", "जोधपुर", 26.2389, 73.0243),
        DistrictLocation("Gujarat", "Rajkot", "राजकोट", 22.3039, 70.8022),
        DistrictLocation("Gujarat", "Anand", "आणंद", 22.5645, 72.9289),
        DistrictLocation("Gujarat", "Surat", "सूरत", 21.1702, 72.8311),
        DistrictLocation("Bihar", "Patna", "पटना", 25.5941, 85.1376),
        DistrictLocation("Bihar", "Muzaffarpur", "मुजफ्फरपुर", 26.1197, 85.3910),
        DistrictLocation("West Bengal", "Bardhaman", "बर्धमान", 23.2324, 87.8615),
        DistrictLocation("West Bengal", "Siliguri", "सिलीगुड़ी", 26.7271, 88.3953),
        DistrictLocation("Karnataka", "Belagavi", "बेलगावी", 15.8497, 74.4977),
        DistrictLocation("Karnataka", "Bengaluru", "बेंगलुरु", 12.9716, 77.5946),
        DistrictLocation("Karnataka", "Mysuru", "मैसूरु", 12.2958, 76.6394),
        DistrictLocation("Tamil Nadu", "Thanjavur", "तंजावुर", 10.7870, 79.1378),
        DistrictLocation("Tamil Nadu", "Coimbatore", "कोयंबटूर", 11.0168, 76.9558),
        DistrictLocation("Tamil Nadu", "Madurai", "मदुरै", 9.9252, 78.1198),
        DistrictLocation("Andhra Pradesh", "Guntur", "गुंटूर", 16.3067, 80.4365),
        DistrictLocation("Andhra Pradesh", "Vijayawada", "विजयवाड़ा", 16.5062, 80.6480),
        DistrictLocation("Telangana", "Warangal", "वारंगल", 17.9689, 79.5941),
        DistrictLocation("Telangana", "Hyderabad", "हैदराबाद", 17.3850, 78.4867),
        DistrictLocation("Kerala", "Kochi", "कोच्चि", 9.9312, 76.2673),
        DistrictLocation("Kerala", "Palakkad", "पलक्कड़", 10.7867, 76.6548),
        DistrictLocation("Odisha", "Cuttack", "कटक", 20.4625, 85.8830),
        DistrictLocation("Odisha", "Sambalpur", "संबलपुर", 21.4669, 83.9812),
        DistrictLocation("Chhattisgarh", "Raipur", "रायपुर", 21.2514, 81.6296),
        DistrictLocation("Jharkhand", "Ranchi", "रांची", 23.3441, 85.3096),
        DistrictLocation("Assam", "Guwahati", "गुवाहाटी", 26.1445, 91.7362),
        DistrictLocation("Assam", "Jorhat", "जोरहाट", 26.7509, 94.2037),
        DistrictLocation("Himachal Pradesh", "Shimla", "शिमला", 31.1048, 77.1734),
        DistrictLocation("Uttarakhand", "Dehradun", "देहरादून", 30.3165, 78.0322),
        DistrictLocation("Uttarakhand", "Udham Singh Nagar", "ऊधम सिंह नगर", 28.9610, 79.5152),
        DistrictLocation("Jammu & Kashmir", "Srinagar", "श्रीनगर", 34.0837, 74.7973),
        DistrictLocation("Jammu & Kashmir", "Jammu", "जम्मू", 32.7266, 74.8570),
        DistrictLocation("Delhi", "New Delhi", "नई दिल्ली", 28.6139, 77.2090),
        DistrictLocation("Goa", "Panaji", "पणजी", 15.4909, 73.8278),
        DistrictLocation("Chandigarh", "Chandigarh", "चंडीगढ़", 30.7333, 76.7794),
        DistrictLocation("Puducherry", "Puducherry", "पुदुचेरी", 11.9416, 79.8083),
        DistrictLocation("Tripura", "Agartala", "अगरतला", 23.8315, 91.2868),
        DistrictLocation("Meghalaya", "Shillong", "शिलांग", 25.5788, 91.8933),
        DistrictLocation("Manipur", "Imphal", "इम्फाल", 24.8170, 93.9368),
        DistrictLocation("Nagaland", "Dimapur", "दीमापुर", 25.9091, 93.7266),
        DistrictLocation("Mizoram", "Aizawl", "आइजोल", 23.7271, 92.7176),
        DistrictLocation("Arunachal Pradesh", "Itanagar", "ईटानगर", 27.0844, 93.6053),
        DistrictLocation("Sikkim", "Gangtok", "गंगटोक", 27.3389, 88.6065),
        DistrictLocation("Ladakh", "Leh", "लेह", 34.1526, 77.5771),
        DistrictLocation("Andaman & Nicobar Islands", "Port Blair", "पोर्ट ब्लेयर", 11.6234, 92.7265),
        DistrictLocation("Dadra & Nagar Haveli and Daman & Diu", "Silvassa", "सिलवासा", 20.2766, 73.0083),
        DistrictLocation("Lakshadweep", "Kavaratti", "कवरत्ती", 10.5667, 72.6417)
    )

    val defaultCategories: List<CropCategory> = listOf(
        CropCategory("cereals", "Cereals", "अनाज", "grain", 1, true),
        CropCategory("pulses", "Pulses", "दलहन", "eco", 2, true),
        CropCategory("vegetables", "Vegetables", "सब्जियां", "spa", 3, true),
        CropCategory("fruits", "Fruits", "फल", "nutrition", 4, true),
        CropCategory("oilseeds", "Oilseeds", "तिलहन", "water_drop", 5, true),
        CropCategory("cash_crops", "Cash Crops", "नकदी फसलें", "payments", 6, true),
        CropCategory("spices", "Spices", "मसाले", "local_florist", 7, true)
    )

    val defaultCropGuides: List<CropGuide>
        get() = CertifiedCropCatalog.allGuides

    val defaultSchemes: List<GovernmentScheme> = listOf(
        GovernmentScheme(
            id = "pm_kisan",
            nameEn = "PM-KISAN Samman Nidhi",
            nameHi = "पीएम-किसान सम्मान निधि योजना",
            descriptionEn = "Central sector income support scheme providing ₹6,000 per year directly into bank accounts of eligible landholding farmer families in three equal installments of ₹2,000.",
            descriptionHi = "केंद्र सरकार की आय सहायता योजना, जिसके अंतर्गत पात्र भूमिधारक किसान परिवारों को हर वर्ष ₹6,000 तीन समान किस्तों (₹2,000 प्रत्येक) में सीधे बैंक खाते में दिए जाते हैं।",
            eligibilityEn = "Small, marginal, and eligible landholding farmer families as per state land records, subject to institutional & income-tax exclusion criteria.",
            eligibilityHi = "राज्य भूमि रिकॉर्ड के अनुसार पात्र भूमिधारक किसान परिवार (संस्थागत भूमिधारक व आयकर दाता अपवाद के अधीन)।",
            benefitsEn = "₹6,000 annual direct benefit transfer (DBT) in 3 installments every 4 months.",
            benefitsHi = "हर 4 महीने में ₹2,000 की 3 किस्तों में कुल ₹6,000 प्रति वर्ष सीधे खाते में।",
            documentsEn = "Aadhaar Card, Land ownership records (Khatauni/RoR), Aadhaar-seeded Bank Account, active mobile number for e-KYC.",
            documentsHi = "आधार कार्ड, भूमि स्वामित्व दस्तावेज़ (खतौनी), आधार-लिंक्ड बैंक खाता, ई-केवाईसी हेतु मोबाइल नंबर।",
            applicationProcessEn = "Register online at pmkisan.gov.in, via nearest CSC center, or through State Agriculture Nodal Officer and complete e-KYC.",
            applicationProcessHi = "pmkisan.gov.in पोर्टल, नजदीकी सीएससी केंद्र या राज्य कृषि नोडल अधिकारी के माध्यम से पंजीकरण व ई-केवाईसी कराएं।",
            officialUrl = "https://pmkisan.gov.in/",
            stateApplicability = "All India",
            lastVerifiedDate = "2026-12-05",
            active = true
        ),
        GovernmentScheme(
            id = "pmfby",
            nameEn = "Pradhan Mantri Fasal Bima Yojana (PMFBY)",
            nameHi = "प्रधानमंत्री फसल बीमा योजना (PMFBY)",
            descriptionEn = "Comprehensive crop insurance scheme protecting farmers against natural calamities, pests, and diseases from pre-sowing to post-harvest stages.",
            descriptionHi = "प्राकृतिक आपदाओं, कीटों और रोगों से होने वाले फसल नुकसान की भरपाई के लिए व्यापक फसल बीमा योजना।",
            eligibilityEn = "All farmers including sharecroppers and tenant farmers growing notified crops in notified areas.",
            eligibilityHi = "अधिसूचित क्षेत्रों में अधिसूचित फसल उगाने वाले सभी किसान (बटाईदार व किरायेदार किसान सहित)।",
            benefitsEn = "Low farmer premium: 2% for Kharif, 1.5% for Rabi, and 5% for commercial/horticultural crops; balance subsidized by Central & State Governments.",
            benefitsHi = "कम प्रीमियम दर: खरीफ के लिए 2%, रबी के लिए 1.5% और बागवानी/वाणिज्यिक फसलों के लिए 5%; शेष सरकार द्वारा वहन।",
            documentsEn = "Aadhaar Card, Bank Passbook, Land Record / Sowing Certificate, Lease agreement (if tenant farmer).",
            documentsHi = "आधार कार्ड, बैंक पासबुक, भूमि रिकॉर्ड / बुवाई प्रमाण-पत्र।",
            applicationProcessEn = "Apply via pmfby.gov.in, nearest CSC, cooperative society, or bank branch before the seasonal cut-off date.",
            applicationProcessHi = "सीज़न की अंतिम तिथि से पहले pmfby.gov.in, नजदीकी सीएससी या बैंक शाखा से आवेदन करें।",
            officialUrl = "https://pmfby.gov.in/",
            stateApplicability = "All India (Participating States)",
            lastVerifiedDate = "2026-12-05",
            active = true
        ),
        GovernmentScheme(
            id = "kcc",
            nameEn = "Kisan Credit Card (KCC)",
            nameHi = "किसान क्रेडिट कार्ड (KCC)",
            descriptionEn = "Provides timely, affordable short-term agricultural credit for seeds, fertilizers, equipment, animal husbandry, and fisheries.",
            descriptionHi = "बीज, खाद, कृषि उपकरण, पशुपालन और मत्स्य पालन के लिए समय पर और सस्ती ब्याज दर पर कृषि ऋण सुविधा।",
            eligibilityEn = "Individual/joint owner cultivators, tenant farmers, oral lessees, SHGs, dairy & fisheries farmers.",
            eligibilityHi = "भूमि मालिक किसान, बटाईदार, स्वयं सहायता समूह, डेयरी और मत्स्य पालक किसान।",
            benefitsEn = "Short-term crop loans up to ₹3 lakh with interest subvention (effective rate as low as 4% per annum on prompt repayment).",
            benefitsHi = "₹3 लाख तक के अल्पकालिक फसल ऋण पर ब्याज अनुदान (समय पर भुगतान करने पर प्रभावी ब्याज दर लगभग 4% वार्षिक)।",
            documentsEn = "Filled KCC application, Identity & Address proof, Land records / crop sowing proof, passport photographs.",
            documentsHi = "केसीसी आवेदन फॉर्म, पहचान व पता प्रमाण, भूमि रिकॉर्ड / बुवाई प्रमाण और पासपोर्ट फोटो।",
            applicationProcessEn = "Apply at any Commercial Bank, Regional Rural Bank (RRB), Cooperative Bank, or via Jansamarth portal.",
            applicationProcessHi = "किसी भी वाणिज्यिक बैंक, क्षेत्रीय ग्रामीण बैंक, सहकारी बैंक या जनसमर्थ पोर्टल से आवेदन करें।",
            officialUrl = "https://www.jansamarth.in/",
            stateApplicability = "All India",
            lastVerifiedDate = "2026-12-05",
            active = true
        ),
        GovernmentScheme(
            id = "soil_health_card",
            nameEn = "Soil Health Card Scheme",
            nameHi = "मृदा स्वास्थ्य कार्ड योजना",
            descriptionEn = "Provides farmers with a crop-wise soil nutrient report (12 parameters including N, P, K, pH, EC, Organic Carbon, Zinc, Boron) to optimize fertilizer use.",
            descriptionHi = "खेत की मिट्टी के 12 पोषक तत्वों (N, P, K, pH, जैविक कार्बन, जिंक आदि) की जांच कर फसल-वार संतुलित खाद की सिफारिश दी जाती है।",
            eligibilityEn = "All Indian farmers across every state and union territory.",
            eligibilityHi = "भारत के सभी राज्यों और केंद्र शासित प्रदेशों के सभी किसान।",
            benefitsEn = "Free or nominal-cost soil testing, balanced fertilizer recommendations reducing input cost and improving soil fertility.",
            benefitsHi = "निःशुल्क/न्यूनतम शुल्क मिट्टी जांच और सटीक उर्वरक सलाह, जिससे खाद खर्च घटता है और उपज बढ़ती है।",
            documentsEn = "Farmer name, mobile number, village/khasra number, and soil sample from farm plot.",
            documentsHi = "किसान का नाम, मोबाइल नंबर, गांव/खसरा नंबर और खेत की मिट्टी का नमूना।",
            applicationProcessEn = "Contact local Krishi Vigyan Kendra (KVK), State Soil Testing Lab, or view reports online at soilhealth.dac.gov.in.",
            applicationProcessHi = "नजदीकी कृषि विज्ञान केंद्र (KVK), मृदा परीक्षण प्रयोगशाला से संपर्क करें या soilhealth.dac.gov.in पर रिपोर्ट देखें।",
            officialUrl = "https://soilhealth.dac.gov.in/",
            stateApplicability = "All India",
            lastVerifiedDate = "2026-12-05",
            active = true
        ),
        GovernmentScheme(
            id = "smam_equipment",
            nameEn = "SMAM Agriculture Equipment Subsidy",
            nameHi = "कृषि यंत्र अनुदान योजना (SMAM)",
            descriptionEn = "Sub-Mission on Agricultural Mechanization offering capital subsidies for tractors, rotavators, seed drills, sprayers, threshers, and Custom Hiring Centers.",
            descriptionHi = "ट्रैक्टर, रोटावेटर, सीड ड्रिल, स्प्रेयर, थ्रेशर और कस्टम हायरिंग सेंटर स्थापित करने हेतु सरकारी सब्सिडी योजना।",
            eligibilityEn = "Individual farmers (priority to SC/ST, women, small & marginal farmers) and Farmer Producer Organizations (FPOs).",
            eligibilityHi = "व्यक्तिगत किसान (लघु, सीमांत, महिला व अनुसूचित जाति/जनजाति किसानों को प्राथमिकता) एवं किसान उत्पादक संगठन (FPO)।",
            benefitsEn = "Subsidy typically ranging from 40% to 50% on approved farm machinery (up to 80% for eligible Custom Hiring Centers / Farm Machinery Banks).",
            benefitsHi = "स्वीकृत कृषि यंत्रों पर सामान्यतः 40% से 50% तक अनुदान (कस्टम हायरिंग सेंटर हेतु राज्य/केंद्र मानदंडानुसार उच्च अनुदान)।",
            documentsEn = "Aadhaar Card, Land Record, Bank Account details, Caste certificate (if applicable), machinery quotation from empanelled dealer.",
            documentsHi = "आधार कार्ड, भूमि दस्तावेज़, बैंक खाता विवरण, जाति प्रमाण-पत्र (यदि लागू हो) और पंजीकृत डीलर का कोटेशन।",
            applicationProcessEn = "Register on agrimachinery.nic.in or your State DBT Agriculture portal during open booking windows.",
            applicationProcessHi = "agrimachinery.nic.in या अपने राज्य के कृषि डीबीटी पोर्टल पर आवेदन विंडो खुलने पर ऑनलाइन पंजीकरण करें।",
            officialUrl = "https://agrimachinery.nic.in/",
            stateApplicability = "All India (State Portal Implementation)",
            lastVerifiedDate = "2026-12-05",
            active = true
        ),
        GovernmentScheme(
            id = "pm_kusum",
            nameEn = "PM-KUSUM Solar Pump & State Farm Subsidy",
            nameHi = "पीएम-कुसुम सोलर पंप एवं राज्य कृषि योजना",
            descriptionEn = "Supports installation of standalone solar agricultural water pumps and solarization of grid-connected pumps, reducing diesel and electricity costs.",
            descriptionHi = "सिंचाई हेतु सोलर कृषि पंप लगाने और डीजल/बिजली खर्च कम करने के लिए केंद्र व राज्य सरकार की संयुक्त सब्सिडी योजना।",
            eligibilityEn = "Individual farmers, farmer groups, cooperatives, and panchayats with agricultural land and water source.",
            eligibilityHi = "कृषि भूमि और जल स्रोत वाले व्यक्तिगत किसान, किसान समूह और सहकारी समितियां।",
            benefitsEn = "Combined Central + State subsidy generally covering 60% of standalone solar pump benchmark cost (with optional bank loan support).",
            benefitsHi = "सोलर पंप की मानक लागत पर केंद्र व राज्य सरकार द्वारा लगभग 60% तक अनुदान।",
            documentsEn = "Aadhaar Card, Land ownership record, Bank Passbook, Passport photo, existing borewell/water source declaration.",
            documentsHi = "आधार कार्ड, भूमि स्वामित्व कागज़ात, बैंक पासबुक, फोटो और जल स्रोत घोषणा।",
            applicationProcessEn = "Apply ONLY through your State Energy / Agriculture Department official PM-KUSUM portal listed on pmkusum.mnre.gov.in.",
            applicationProcessHi = "केवल pmkusum.mnre.gov.in पर सूचीबद्ध अपने राज्य के आधिकारिक पोर्टल के माध्यम से आवेदन करें।",
            officialUrl = "https://pmkusum.mnre.gov.in/",
            stateApplicability = "All India (State Implemented)",
            lastVerifiedDate = "2026-12-05",
            active = true
        )
    )

    val defaultMandiPrices: List<MandiPrice> = listOf(
        MandiPrice("mp_1", "Uttar Pradesh", "Lucknow", "Lucknow Naveen Mandi", "Wheat", "गेहूं", 2275.0, 2490.0, 2385.0, 420.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_2", "Uttar Pradesh", "Kanpur", "Chakeri Krishi Mandi", "Wheat", "गेहूं", 2310.0, 2525.0, 2420.0, 610.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_3", "Madhya Pradesh", "Indore", "Devi Ahilyabai Holkar Mandi", "Wheat", "गेहूं", 2400.0, 2750.0, 2580.0, 980.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_4", "Madhya Pradesh", "Sehore", "Sehore Krishi Upaj Mandi", "Wheat", "गेहूं", 2520.0, 2950.0, 2720.0, 540.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_5", "Punjab", "Ludhiana", "Ludhiana Grain Market", "Paddy (Rice)", "धान", 2300.0, 2560.0, 2410.0, 1450.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_6", "Haryana", "Karnal", "Karnal Anaj Mandi", "Paddy (Rice)", "धान", 2320.0, 2610.0, 2465.0, 1120.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_7", "Maharashtra", "Nashik", "Lasalgaon APMC", "Onion", "प्याज", 1650.0, 2480.0, 2120.0, 1850.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_8", "Maharashtra", "Pune", "Market Yard Gultekdi", "Tomato", "टमाटर", 1400.0, 2250.0, 1820.0, 760.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_9", "Rajasthan", "Kota", "Bhamashah Mandi Kota", "Mustard", "सरसों", 5350.0, 5890.0, 5620.0, 830.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_10", "Rajasthan", "Jaipur", "Muhana Mandi Jaipur", "Mustard", "सरसों", 5400.0, 5950.0, 5690.0, 490.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_11", "Madhya Pradesh", "Indore", "Devi Ahilyabai Holkar Mandi", "Chickpea (Chana)", "चना", 5450.0, 6150.0, 5820.0, 410.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_12", "Gujarat", "Rajkot", "Rajkot Marketing Yard", "Groundnut", "मूंगफली", 5600.0, 6450.0, 6080.0, 920.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_13", "Bihar", "Patna", "Bazar Samiti Mussalahpur", "Maize", "मक्का", 2050.0, 2340.0, 2210.0, 680.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_14", "West Bengal", "Bardhaman", "Bardhaman Krishi Mandi", "Potato", "आलू", 1250.0, 1780.0, 1520.0, 1340.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_15", "Karnataka", "Belagavi", "Belagavi APMC Yard", "Sugarcane / Jaggery", "गुड़", 3400.0, 4150.0, 3820.0, 590.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_16", "Tamil Nadu", "Thanjavur", "Thanjavur Regulated Market", "Paddy (Rice)", "धान", 2240.0, 2510.0, 2390.0, 1180.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_17", "Andhra Pradesh", "Guntur", "Guntur Mirchi Yard", "Red Chilli", "लाल मिर्च", 13200.0, 18500.0, 16100.0, 950.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_18", "Telangana", "Warangal", "Enumamula Agricultural Market", "Cotton", "कपास", 6950.0, 7750.0, 7380.0, 1240.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_19", "Kerala", "Kochi", "Ernakulam Spice Market", "Black Pepper", "काली मिर्च", 58500.0, 64200.0, 61400.0, 180.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_20", "Odisha", "Cuttack", "Cuttack Malgodown Mandi", "Paddy (Rice)", "धान", 2280.0, 2490.0, 2380.0, 720.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_21", "Chhattisgarh", "Raipur", "Raipur Krishi Upaj Mandi", "Soybean", "सोयाबीन", 4480.0, 4950.0, 4740.0, 640.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_22", "Assam", "Guwahati", "Pamohi Wholesale Market", "Ginger", "अदरक", 4800.0, 6200.0, 5550.0, 310.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_23", "Himachal Pradesh", "Shimla", "Dhalli Fruit & Veg Mandi", "Apple", "सेब", 6500.0, 9800.0, 8200.0, 430.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true),
        MandiPrice("mp_24", "Delhi", "New Delhi", "Azadpur Mandi", "Tomato", "टमाटर", 1600.0, 2600.0, 2100.0, 2400.0, "2026-12-05", "Agmarknet / eNAM Reference (Demo)", true, true)
    )

    val defaultNotifications: List<NotificationItem> = listOf(
        NotificationItem(
            id = "notif_rabi_cri",
            titleEn = "Rabi Wheat Advisory: CRI Stage Irrigation",
            titleHi = "रबी गेहूं सलाह: 21वें दिन पहली सिंचाई",
            bodyEn = "Ensure timely Crown Root Initiation (CRI) irrigation 20–22 days after wheat sowing for stronger tillering and higher grain yield.",
            bodyHi = "गेहूं की बुवाई के 20–22 दिन बाद पहली सिंचाई (ताज मूल अवस्था) अवश्य करें, इससे कल्ले मजबूत निकलते हैं और उपज बढ़ती है।",
            category = "ADVISORY",
            targetState = "All India",
            active = true
        ),
        NotificationItem(
            id = "notif_pmkisan_ekyc",
            titleEn = "PM-KISAN Reminder: Verify e-KYC & Land Seeding",
            titleHi = "पीएम-किसान सूचना: ई-केवाईसी व भूमि सत्यापन जांचें",
            bodyEn = "Check your beneficiary status on pmkisan.gov.in and ensure bank Aadhaar seeding is active to avoid installment delays.",
            bodyHi = "किस्त में देरी से बचने के लिए pmkisan.gov.in पर अपना लाभार्थी स्टेटस और बैंक आधार सीडिंग अवश्य जांच लें।",
            category = "SCHEME",
            targetState = "All India",
            active = true
        )
    )

    val sampleAgriShops: List<AgriShopInfo> = listOf(
        AgriShopInfo(
            "Pradhan Mantri Kisan Samriddhi Kendra (PMKSK)",
            "प्रधानमंत्री किसान समृद्धि केंद्र (PMKSK)",
            "Fertilizers, Seeds & Soil Testing",
            "खाद, बीज एवं मिट्टी जांच",
            "Block & Tehsil Centers Nationwide",
            "Government-authorized fertilizers at MRP, certified seeds, soil testing guidance.",
            "उचित दर पर उर्वरक, प्रमाणित बीज और मिट्टी जांच सहायता।"
        ),
        AgriShopInfo(
            "IFFCO Bazaar Cooperative Center",
            "इफको बाज़ार सहकारी केंद्र",
            "Nano Urea, Bio-Fertilizers & Seeds",
            "नैनो यूरिया, जैव उर्वरक एवं बीज",
            "District Cooperative Societies",
            "Nano Urea, Nano DAP, Sagarika seaweed extract, and crop protection.",
            "नैनो यूरिया, नैनो डीएपी, सागरिका और फसल सुरक्षा उत्पाद।"
        ),
        AgriShopInfo(
            "Krishi Vigyan Kendra (KVK) Seed & Advisory Hub",
            "कृषि विज्ञान केंद्र (KVK) बीज व सलाह केंद्र",
            "Foundation Seeds & Training",
            "आधार बीज एवं किसान प्रशिक्षण",
            "Every Agricultural District",
            "University-certified foundation seeds, Trichoderma, and free agronomy advice.",
            "विश्वविद्यालय प्रमाणित बीज, ट्राइकोडर्मा व निःशुल्क कृषि परामर्श।"
        )
    )

    val farmerEducationTips: List<EducationTip> = listOf(
        EducationTip(
            "Soil Testing Saves 20–30% Fertilizer Cost",
            "मिट्टी जांच से खाद खर्च में 20–30% बचत",
            "Test your soil every 2 years via Soil Health Card before buying DAP and Urea to avoid overuse and improve root health.",
            "डीएपी और यूरिया खरीदने से पहले हर 2 साल में मिट्टी की जांच कराएं, इससे अनावश्यक खर्च बचता है और मिट्टी की उपजाऊ शक्ति बढ़ती है।",
            "SOIL HEALTH"
        ),
        EducationTip(
            "Seed Treatment Prevents Early Wilt & Root Rot",
            "बीजोपचार से उकठा व जड़ सड़न से बचाव",
            "Treating seeds with Trichoderma (5–10 g/kg seed) or approved fungicides costs under ₹150/acre and protects seedlings for 30 days.",
            "बुवाई से पहले ट्राइकोडर्मा (5–10 ग्राम/किग्रा बीज) से बीजोपचार करने पर ₹150 से कम खर्च में फसल 30 दिन तक रोगमुक्त रहती है।",
            "CROP PROTECTION"
        ),
        EducationTip(
            "Drip Irrigation Doubles Water Efficiency",
            "ड्रिप सिंचाई से पानी की 50% तक बचत",
            "Switch vegetables and orchards to drip irrigation with state micro-irrigation subsidies (PDMC) for higher uniform yields.",
            "सब्जी व बागवानी में सरकारी सब्सिडी (PDMC) के साथ ड्रिप सिंचाई अपनाएं और कम पानी में अधिक गुणवत्तापूर्ण उपज पाएं।",
            "WATER SAVING"
        ),
        EducationTip(
            "Check Cross-Mandi Rates Before Transporting",
            "फसल ले जाने से पहले मंडी भाव तुलना करें",
            "Compare modal prices across nearby districts and grade produce cleanly to earn ₹150–₹400/quintal higher realization.",
            "अनाज की साफ सफाई व ग्रेडिंग कर आसपास की मंडियों के भाव तुलना करें, इससे प्रति क्विंटल ₹150–₹400 अधिक मिल सकते हैं।",
            "SMART SELLING"
        )
    )
}
