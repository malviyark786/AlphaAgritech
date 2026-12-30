package com.example.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class AgriShopDirectoryItem(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val categoryKey: String,
    val categoryEn: String,
    val categoryHi: String,
    val regionCoverage: String,
    val servicesEn: String,
    val servicesHi: String,
    val officialUrl: String? = null,
    val helpline: String? = null
)

@Immutable
data class FarmerEducationGuide(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val summaryEn: String,
    val summaryHi: String,
    val stepsEn: List<String>,
    val stepsHi: List<String>,
    val impactBadgeEn: String,
    val impactBadgeHi: String,
    val tag: String
)

object AgriDirectoryData {

    val expandedGovernmentSchemes: List<GovernmentScheme> = SeedData.defaultSchemes + listOf(
        GovernmentScheme(
            id = "pdmc_drip",
            nameEn = "Per Drop More Crop (Micro-Irrigation Subsidy)",
            nameHi = "पर ड्रॉप मोर क्रॉप (ड्रिप व स्प्रिंकलर सिंचाई अनुदान)",
            descriptionEn = "Promotes drip and sprinkler micro-irrigation systems to save 40–60% irrigation water and boost horticulture and field crop yields.",
            descriptionHi = "ड्रिप और स्प्रिंकलर सूक्ष्म सिंचाई प्रणाली अपनाने पर 40–60% पानी की बचत और अधिक उपज हेतु सरकारी अनुदान योजना।",
            eligibilityEn = "All Indian farmers with cultivable land and water source; higher subsidy for small, marginal, SC/ST and women farmers.",
            eligibilityHi = "कृषि भूमि व जल स्रोत वाले सभी किसान (लघु, सीमांत, महिला व अनुसूचित जाति/जनजाति किसानों को अधिक अनुदान)।",
            benefitsEn = "55% subsidy for small & marginal farmers and 45% for other farmers (many states add top-up subsidy up to 75–90%).",
            benefitsHi = "लघु व सीमांत किसानों को 55% और अन्य किसानों को 45% अनुदान (कई राज्यों में अतिरिक्त राज्य टॉप-अप सहित 75–90% तक)।",
            documentsEn = "Aadhaar Card, Land Record (Khatauni/7-12), Bank Passbook, Passport Photo, Empanelled Vendor Quotation.",
            documentsHi = "आधार कार्ड, भूमि दस्तावेज़ (खतौनी/7-12), बैंक पासबुक, पासपोर्ट फोटो, पंजीकृत कंपनी का कोटेशन।",
            applicationProcessEn = "Apply via your State Horticulture / Agriculture DBT portal or check guidelines on pmksy.gov.in.",
            applicationProcessHi = "अपने राज्य के उद्यानिकी/कृषि डीबीटी पोर्टल पर ऑनलाइन आवेदन करें या pmksy.gov.in पर निर्देश देखें।",
            officialUrl = "https://pmksy.gov.in/",
            stateApplicability = "All India (State Portal Implementation)",
            lastVerifiedDate = "2026-12-10",
            active = true
        ),
        GovernmentScheme(
            id = "pkvy_organic",
            nameEn = "Paramparagat Krishi Vikas Yojana (PKVY Organic)",
            nameHi = "परंपरागत कृषि विकास योजना (जैविक खेती अनुदान)",
            descriptionEn = "Cluster-based organic farming scheme supporting chemical-free cultivation, PGS-India certification, bio-inputs, and organic market linkage.",
            descriptionHi = "क्लस्टर आधारित जैविक खेती को बढ़ावा देने, पीजीएस-इंडिया प्रमाणन, जैविक खाद और बाजार जुड़ाव हेतु सरकारी सहायता।",
            eligibilityEn = "Farmers joining a 20-hectare (50-acre) village organic cluster (up to 2 hectares per farmer).",
            eligibilityHi = "20 हेक्टेयर (50 एकड़) के गांव जैविक क्लस्टर से जुड़ने वाले किसान (प्रति किसान अधिकतम 2 हेक्टेयर)।",
            benefitsEn = "Financial assistance of ₹31,500 per hectare over 3 years for organic inputs, certification, packaging, and value addition.",
            benefitsHi = "3 वर्षों में ₹31,500 प्रति हेक्टेयर की सहायता (जैविक आदान, प्रमाणन, पैकेजिंग व मार्केटिंग हेतु)।",
            documentsEn = "Aadhaar Card, Land Record, Bank Account linked with Aadhaar, Cluster Group Registration.",
            documentsHi = "आधार कार्ड, भूमि रिकॉर्ड, आधार-लिंक्ड बैंक खाता, जैविक क्लस्टर समूह पंजीकरण।",
            applicationProcessEn = "Contact your District Agriculture Officer / Regional Council or register on pgsindia-ncof.gov.in.",
            applicationProcessHi = "जिला कृषि अधिकारी / क्षेत्रीय परिषद से संपर्क करें या pgsindia-ncof.gov.in पर पंजीकरण करें।",
            officialUrl = "https://pgsindia-ncof.gov.in/",
            stateApplicability = "All India",
            lastVerifiedDate = "2026-12-10",
            active = true
        ),
        GovernmentScheme(
            id = "pm_kmy_pension",
            nameEn = "PM Kisan Maandhan Yojana (Farmer Pension)",
            nameHi = "पीएम किसान मानधन योजना (किसान पेंशन)",
            descriptionEn = "Voluntary contributory pension scheme providing assured ₹3,000 monthly pension to small and marginal farmers after turning 60.",
            descriptionHi = "लघु एवं सीमांत किसानों को 60 वर्ष की आयु के बाद ₹3,000 मासिक निश्चित पेंशन प्रदान करने वाली स्वैच्छिक योजना।",
            eligibilityEn = "Small & marginal farmers aged 18 to 40 years owning up to 2 hectares of cultivable land.",
            eligibilityHi = "18 से 40 वर्ष की आयु के लघु व सीमांत किसान जिनके पास 2 हेक्टेयर तक कृषि भूमि है।",
            benefitsEn = "Assured ₹3,000/month pension from age 60; Government matches 100% of farmer's monthly contribution (₹55–₹200).",
            benefitsHi = "60 वर्ष बाद ₹3,000/माह पेंशन; किसान के मासिक अंशदान (₹55–₹200) के बराबर राशि सरकार भी जमा करती है।",
            documentsEn = "Aadhaar Card, Savings Bank Account / PM-KISAN Account, Landholding Proof.",
            documentsHi = "आधार कार्ड, बचत बैंक खाता / पीएम-किसान खाता, भूमि स्वामित्व प्रमाण।",
            applicationProcessEn = "Enroll online at maandhan.in or at your nearest Common Service Centre (CSC).",
            applicationProcessHi = "maandhan.in पर ऑनलाइन या नजदीकी कॉमन सर्विस सेंटर (CSC) पर पंजीकरण करें।",
            officialUrl = "https://maandhan.in/",
            stateApplicability = "All India",
            lastVerifiedDate = "2026-12-10",
            active = true
        ),
        GovernmentScheme(
            id = "enam_market",
            nameEn = "e-NAM (National Agriculture Market)",
            nameHi = "ई-नाम (राष्ट्रीय कृषि बाज़ार पोर्टल)",
            descriptionEn = "Pan-India electronic trading portal linking APMC mandis for transparent online bidding, quality assaying, and direct bank payment.",
            descriptionHi = "देशभर की मंडियों को जोड़ने वाला ऑनलाइन व्यापार पोर्टल, जहाँ पारदर्शी बोली, ग्रेडिंग और सीधे बैंक खाते में भुगतान मिलता है।",
            eligibilityEn = "All Indian farmers, FPOs, and licensed traders across participating APMC mandis.",
            eligibilityHi = "भाग लेने वाली एपीएमसी मंडियों के सभी किसान, एफपीओ और लाइसेंस प्राप्त व्यापारी।",
            benefitsEn = "Better price discovery across mandis, transparent electronic weighing, assaying lab testing, and online DBT payment.",
            benefitsHi = "विभिन्न मंडियों में बेहतर भाव, पारदर्शी इलेक्ट्रॉनिक तौल, गुणवत्ता जांच और सीधा बैंक भुगतान।",
            documentsEn = "Aadhaar Card / Valid ID, Bank Account with IFSC, Active Mobile Number.",
            documentsHi = "आधार कार्ड / पहचान पत्र, आईएफएससी सहित बैंक खाता, सक्रिय मोबाइल नंबर।",
            applicationProcessEn = "Register free at enam.gov.in or at the e-NAM registration desk inside your local APMC mandi.",
            applicationProcessHi = "enam.gov.in पर निःशुल्क पंजीकरण करें या अपनी स्थानीय मंडी के ई-नाम सहायता डेस्क पर जाएं।",
            officialUrl = "https://www.enam.gov.in/",
            stateApplicability = "All India",
            lastVerifiedDate = "2026-12-10",
            active = true
        ),
        GovernmentScheme(
            id = "aif_infra",
            nameEn = "Agriculture Infrastructure Fund (AIF)",
            nameHi = "कृषि अवसंरचना कोष (कोल्ड स्टोरेज व गोदाम ऋण)",
            descriptionEn = "Medium-to-long-term debt financing for post-harvest infrastructure such as warehouses, cold storages, grading units, and custom hiring centers.",
            descriptionHi = "गोदाम, कोल्ड स्टोरेज, ग्रेडिंग यूनिट और कस्टम हायरिंग सेंटर जैसे कृषि ढांचे के निर्माण हेतु ब्याज अनुदानित ऋण योजना।",
            eligibilityEn = "Farmers, FPOs, PACS, Agri-entrepreneurs, and Self-Help Groups.",
            eligibilityHi = "किसान, एफपीओ (FPO), पैक्स (PACS), कृषि उद्यमी और स्वयं सहायता समूह।",
            benefitsEn = "3% annual interest subvention on loans up to ₹2 crore for up to 7 years plus CGTMSE credit guarantee coverage.",
            benefitsHi = "₹2 करोड़ तक के ऋण पर 7 वर्ष तक 3% वार्षिक ब्याज अनुदान एवं क्रेडिट गारंटी सहायता।",
            documentsEn = "Aadhaar & PAN, Detailed Project Report (DPR), Land Lease/Ownership Papers, Bank KYC.",
            documentsHi = "आधार व पैन कार्ड, प्रोजेक्ट रिपोर्ट (DPR), भूमि स्वामित्व/लीज कागज़ात, बैंक केवाईसी।",
            applicationProcessEn = "Apply online through agriinfra.dac.gov.in and choose your preferred lending bank.",
            applicationProcessHi = "agriinfra.dac.gov.in पोर्टल पर ऑनलाइन आवेदन करें और अपना बैंक चुनें।",
            officialUrl = "https://agriinfra.dac.gov.in/",
            stateApplicability = "All India",
            lastVerifiedDate = "2026-12-10",
            active = true
        ),
        GovernmentScheme(
            id = "mahadbt_agri",
            nameEn = "MahaDBT Farmer Schemes Portal (Maharashtra)",
            nameHi = "महा-डीबीटी शेतकरी योजना पोर्टल (महाराष्ट्र)",
            descriptionEn = "Single-window portal for Maharashtra farmers covering drip irrigation, farm ponds, tractors, polyhouses, and seed subsidies.",
            descriptionHi = "महाराष्ट्र के किसानों के लिए ड्रिप सिंचाई, शेततळे (खेत तालाब), ट्रैक्टर, पॉलीहाउस व बीज अनुदान का एकल पोर्टल।",
            eligibilityEn = "Resident farmers of Maharashtra with 7/12 (Satbara) and 8A land records.",
            eligibilityHi = "7/12 (सातबारा) और 8A भूमि रिकॉर्ड वाले महाराष्ट्र राज्य के किसान।",
            benefitsEn = "Direct bank transfer subsidies across 15+ state agricultural mechanization and horticulture schemes.",
            benefitsHi = "15+ राज्य कृषि यंत्रीकरण और बागवानी योजनाओं का सीधा बैंक अनुदान।",
            documentsEn = "Aadhaar Card, 7/12 & 8A Extract, Aadhaar-linked Bank Account, Caste Certificate (if applicable).",
            documentsHi = "आधार कार्ड, 7/12 व 8A उतारा, आधार-लिंक्ड बैंक खाता, जाति प्रमाण-पत्र (यदि लागू हो)।",
            applicationProcessEn = "Register using Aadhaar on mahadbt.maharashtra.gov.in and select desired scheme components.",
            applicationProcessHi = "mahadbt.maharashtra.gov.in पर आधार से पंजीकरण करें और अपनी आवश्यक योजना चुनें।",
            officialUrl = "https://mahadbt.maharashtra.gov.in/",
            stateApplicability = "Maharashtra",
            lastVerifiedDate = "2026-12-10",
            active = true
        ),
        GovernmentScheme(
            id = "mp_kisan_kalyan",
            nameEn = "Mukhyamantri Kisan Kalyan Yojana (Madhya Pradesh)",
            nameHi = "मुख्यमंत्री किसान कल्याण योजना (मध्य प्रदेश)",
            descriptionEn = "State top-up income support scheme for Madhya Pradesh farmers enrolled under PM-KISAN.",
            descriptionHi = "मध्य प्रदेश के पीएम-किसान लाभार्थी किसानों के लिए राज्य सरकार की अतिरिक्त वार्षिक आय सहायता योजना।",
            eligibilityEn = "Resident farmers of Madhya Pradesh who are verified beneficiaries of PM-KISAN.",
            eligibilityHi = "मध्य प्रदेश के मूल निवासी किसान जो पीएम-किसान के सत्यापित लाभार्थी हैं।",
            benefitsEn = "Additional ₹6,000 per year from State Government (total ₹12,000/year combined with PM-KISAN).",
            benefitsHi = "राज्य सरकार द्वारा ₹6,000 प्रति वर्ष अतिरिक्त सहायता (पीएम-किसान सहित कुल ₹12,000/वर्ष)।",
            documentsEn = "PM-KISAN Registration ID, Samagra ID, Aadhaar Card, Bank Account, Land Khasra.",
            documentsHi = "पीएम-किसान पंजीकरण आईडी, समग्र आईडी, आधार कार्ड, बैंक खाता, खसरा-खतौनी।",
            applicationProcessEn = "Verified via Patwari/Revenue records and SAARA MP portal (saara.mp.gov.in).",
            applicationProcessHi = "पटवारी/राजस्व सत्यापन एवं सारा एमपी पोर्टल (saara.mp.gov.in) द्वारा पंजीकरण।",
            officialUrl = "https://saara.mp.gov.in/",
            stateApplicability = "Madhya Pradesh",
            lastVerifiedDate = "2026-12-10",
            active = true
        ),
        GovernmentScheme(
            id = "up_agri_dbt",
            nameEn = "UP Agriculture DBT & Seed/Equipment Subsidy (Uttar Pradesh)",
            nameHi = "उत्तर प्रदेश कृषि डीबीटी (बीज व यंत्र अनुदान)",
            descriptionEn = "State DBT portal for Uttar Pradesh farmers offering certified seed subsidy, farm machinery tokens, and solar pump booking.",
            descriptionHi = "उत्तर प्रदेश के किसानों को प्रमाणित बीज, कृषि यंत्र टोकन और सोलर पंप पर डीबीटी अनुदान हेतु आधिकारिक पोर्टल।",
            eligibilityEn = "Farmers residing in Uttar Pradesh registered on the UP Agriculture Farmer Portal.",
            eligibilityHi = "यूपी कृषि किसान पोर्टल पर पंजीकृत उत्तर प्रदेश के सभी किसान।",
            benefitsEn = "Up to 50% DBT subsidy on certified seeds and state-notified farm implements directly to farmer bank accounts.",
            benefitsHi = "प्रमाणित बीज और अधिसूचित कृषि यंत्रों पर 50% तक डीबीटी अनुदान सीधे बैंक खाते में।",
            documentsEn = "Aadhaar Card, UP Khatauni Land Record, Bank Passbook, Mobile Number.",
            documentsHi = "आधार कार्ड, यूपी खतौनी, बैंक पासबुक, सक्रिय मोबाइल नंबर।",
            applicationProcessEn = "Complete farmer registration and generate booking token at agriculture.up.gov.in.",
            applicationProcessHi = "agriculture.up.gov.in पर किसान पंजीकरण करें और अनुदान टोकन बुक करें।",
            officialUrl = "https://agriculture.up.gov.in/",
            stateApplicability = "Uttar Pradesh",
            lastVerifiedDate = "2026-12-10",
            active = true
        )
    )

    fun mergeSchemesWithRemote(remote: List<GovernmentScheme>): List<GovernmentScheme> {
        if (remote.isEmpty()) return expandedGovernmentSchemes
        val remoteById = remote.associateBy { it.id }
        val merged = mutableListOf<GovernmentScheme>()
        expandedGovernmentSchemes.forEach { local ->
            merged.add(remoteById[local.id] ?: local)
        }
        remote.forEach { r ->
            if (expandedGovernmentSchemes.none { it.id == r.id }) {
                merged.add(r)
            }
        }
        return merged
    }

    val agriShopCategories: List<Triple<String, String, String>> = listOf(
        Triple("ALL", "सभी केंद्र", "All Centers"),
        Triple("SEEDS_FERT", "खाद व बीज", "Seeds & Fertilizer"),
        Triple("SOIL_KVK", "मिट्टी व KVK", "Soil & KVK"),
        Triple("MACHINERY", "कृषि यंत्र व CHC", "Machinery & CHC"),
        Triple("ORGANIC", "जैविक आदान", "Organic Inputs"),
        Triple("IRRIGATION", "सिंचाई केंद्र", "Micro-Irrigation"),
        Triple("STORAGE", "भंडारण व मंडी", "Storage & Market")
    )

    val panIndiaAgriShops: List<AgriShopDirectoryItem> = listOf(
        AgriShopDirectoryItem(
            id = "pmksk",
            nameEn = "Pradhan Mantri Kisan Samriddhi Kendra (PMKSK)",
            nameHi = "प्रधानमंत्री किसान समृद्धि केंद्र (PMKSK)",
            categoryKey = "SEEDS_FERT",
            categoryEn = "Fertilizers, Seeds & Soil Help",
            categoryHi = "खाद, बीज एवं मिट्टी सहायता",
            regionCoverage = "All India (Block & Tehsil Level)",
            servicesEn = "MRP-verified Urea/DAP/NPK, certified seeds, soil testing linkage, and scheme helpdesk.",
            servicesHi = "उचित दर पर यूरिया/डीएपी/एनपीके, प्रमाणित बीज, मिट्टी जांच और योजना सहायता डेस्क।",
            officialUrl = "https://fert.nic.in/"
        ),
        AgriShopDirectoryItem(
            id = "iffco_bazaar",
            nameEn = "IFFCO Bazaar Cooperative Center",
            nameHi = "इफको बाज़ार सहकारी केंद्र",
            categoryKey = "SEEDS_FERT",
            categoryEn = "Nano Fertilizers & Seeds",
            categoryHi = "नैनो उर्वरक एवं बीज",
            regionCoverage = "All India (District Cooperative Societies)",
            servicesEn = "Nano Urea, Nano DAP, Sagarika seaweed extract, water-soluble NPK, and crop protection.",
            servicesHi = "नैनो यूरिया, नैनो डीएपी, सागरिका, घुलनशील एनपीके और फसल सुरक्षा उत्पाद।",
            officialUrl = "https://www.iffcobazar.in/"
        ),
        AgriShopDirectoryItem(
            id = "kvk_hub",
            nameEn = "Krishi Vigyan Kendra (KVK) Advisory & Seed Hub",
            nameHi = "कृषि विज्ञान केंद्र (KVK) बीज व सलाह केंद्र",
            categoryKey = "SOIL_KVK",
            categoryEn = "ICAR Foundation Seeds & Training",
            categoryHi = "आईसीएआर आधार बीज एवं प्रशिक्षण",
            regionCoverage = "All 730+ Indian Agricultural Districts",
            servicesEn = "ICAR/University foundation seeds, Trichoderma, soil testing, and free scientist consultation.",
            servicesHi = "विश्वविद्यालय प्रमाणित आधार बीज, ट्राइकोडर्मा, मिट्टी जांच व निःशुल्क कृषि वैज्ञानिक सलाह।",
            officialUrl = "https://kvk.icar.gov.in/"
        ),
        AgriShopDirectoryItem(
            id = "nsc_seeds",
            nameEn = "National Seeds Corporation (NSC) Certified Outlet",
            nameHi = "राष्ट्रीय बीज निगम (NSC) प्रमाणित बीज केंद्र",
            categoryKey = "SEEDS_FERT",
            categoryEn = "Certified & Truthful Seeds",
            categoryHi = "प्रमाणित एवं उन्नत बीज",
            regionCoverage = "All India (Regional Offices & Dealers)",
            servicesEn = "High-yielding certified wheat, paddy, pulses, oilseed, and vegetable seed packets with germination tag.",
            servicesHi = "उच्च उपज वाले गेहूं, धान, दलहन, तिलहन व सब्जी के प्रमाणित बीज अंकुरण गारंटी के साथ।",
            officialUrl = "https://www.indiaseeds.com/"
        ),
        AgriShopDirectoryItem(
            id = "soil_testing_lab",
            nameEn = "State Soil Health Testing Laboratory",
            nameHi = "राज्य मृदा स्वास्थ्य परीक्षण प्रयोगशाला",
            categoryKey = "SOIL_KVK",
            categoryEn = "12-Parameter Soil Lab",
            categoryHi = "12-तत्व मिट्टी जांच प्रयोगशाला",
            regionCoverage = "All India (District Agriculture Offices)",
            servicesEn = "Tests pH, EC, Organic Carbon, N, P, K, Sulphur, Zinc, Iron, Boron with printed Soil Health Card.",
            servicesHi = "मिट्टी का pH, जैविक कार्बन, N, P, K, सल्फर, जिंक व बोरॉन की जांच और मृदा स्वास्थ्य कार्ड।",
            officialUrl = "https://soilhealth.dac.gov.in/"
        ),
        AgriShopDirectoryItem(
            id = "chc_machinery",
            nameEn = "Custom Hiring Center (CHC) — Farm Machinery Bank",
            nameHi = "कस्टम हायरिंग सेंटर (CHC) — कृषि यंत्र बैंक",
            categoryKey = "MACHINERY",
            categoryEn = "Subsidized Tractor & Harvester Rental",
            categoryHi = "किफायती कृषि यंत्र किराया केंद्र",
            regionCoverage = "All India (Panchayat & FPO Hubs)",
            servicesEn = "Affordable hourly rental of laser land leveler, rotavator, happy seeder, boom sprayer, and combine harvester.",
            servicesHi = "लेजर लेवलर, रोटावेटर, हैप्पी सीडर, बूम स्प्रेयर और कंबाइन हार्वेस्टर उचित किराए पर उपलब्ध।",
            officialUrl = "https://agrimachinery.nic.in/"
        ),
        AgriShopDirectoryItem(
            id = "kisan_call_center",
            nameEn = "Kisan Call Centre (KCC) — Free Govt Agri Helpline",
            nameHi = "किसान कॉल सेंटर (KCC) — निःशुल्क कृषि हेल्पलाइन",
            categoryKey = "SOIL_KVK",
            categoryEn = "22-Language Expert Helpline",
            categoryHi = "22 भारतीय भाषाओं में विशेषज्ञ सलाह",
            regionCoverage = "All India (6 AM – 10 PM Daily)",
            servicesEn = "Call toll-free 1800-180-1551 for instant pest diagnosis, dosage advice, and scheme guidance in your local language.",
            servicesHi = "1800-180-1551 (टोल-फ्री) पर कॉल कर अपनी भाषा में कीट-रोग, दवा की मात्रा और योजना सलाह पाएं।",
            helpline = "18001801551"
        ),
        AgriShopDirectoryItem(
            id = "ncof_organic",
            nameEn = "Bio-Fertilizer & Organic Input Hub (NCOF / PGS)",
            nameHi = "जैव उर्वरक व जैविक आदान केंद्र (NCOF)",
            categoryKey = "ORGANIC",
            categoryEn = "Bio-Fertilizers & Biocontrol",
            categoryHi = "जैव खाद एवं जैविक कीट नियंत्रण",
            regionCoverage = "All India (UP, MP, Maharashtra, Punjab, South & NE)",
            servicesEn = "Rhizobium, Azotobacter, PSB, Trichoderma viride, Pseudomonas, and Pheromone traps for low-cost farming.",
            servicesHi = "राइजोबियम, एजोटोबैक्टर, पीएसबी, ट्राइकोडर्मा, स्यूडोमोनास व फेरोमोन ट्रैप उपलब्ध।",
            officialUrl = "https://ncof.dacnet.nic.in/"
        ),
        AgriShopDirectoryItem(
            id = "micro_irrigation_hub",
            nameEn = "PDMC Empanelled Drip & Sprinkler Service Center",
            nameHi = "पंजीकृत ड्रिप एवं स्प्रिंकलर सिंचाई केंद्र",
            categoryKey = "IRRIGATION",
            categoryEn = "Micro-Irrigation & Solar Pump",
            categoryHi = "ड्रिप, स्प्रिंकलर एवं सोलर पंप",
            regionCoverage = "All India (Maharashtra, Gujarat, MP, Rajasthan, AP, TN, UP)",
            servicesEn = "BIS-certified drip laterals, venturi fertigation kits, rain guns, and subsidy installation assistance.",
            servicesHi = "बीआईएस प्रमाणित ड्रिप पाइप, फर्टिगेशन किट, रेन गन और सब्सिडी फाइल सहायता।",
            officialUrl = "https://pmksy.gov.in/"
        ),
        AgriShopDirectoryItem(
            id = "wdra_warehouse",
            nameEn = "WDRA Registered Warehouse & e-NWR Pledge Hub",
            nameHi = "डब्ल्यूडीआरए पंजीकृत गोदाम व उपज भंडारण केंद्र",
            categoryKey = "STORAGE",
            categoryEn = "Scientific Storage & Pledge Loan",
            categoryHi = "वैज्ञानिक भंडारण एवं उपज ऋण",
            regionCoverage = "All India (Major Mandi Towns)",
            servicesEn = "Store grain safely when harvest prices are low and avail 70% pledge loan via electronic Negotiable Warehouse Receipt.",
            servicesHi = "कम भाव के समय अनाज सुरक्षित रखें और वेयरहाउस रसीद पर सस्ता बैंक ऋण लेकर अच्छे भाव पर बेचें।",
            officialUrl = "https://wdra.gov.in/"
        )
    )

    val educationTags: List<Triple<String, String, String>> = listOf(
        Triple("ALL", "सभी विषय", "All Topics"),
        Triple("SPRAY SAFETY", "स्प्रे सुरक्षा", "Spray Safety"),
        Triple("SOIL HEALTH", "मिट्टी स्वास्थ्य", "Soil Health"),
        Triple("CROP PROTECTION", "फसल सुरक्षा", "Crop Protection"),
        Triple("WATER SAVING", "जल बचत", "Water Saving"),
        Triple("SMART SELLING", "बेहतर बिक्री", "Smart Selling"),
        Triple("ORGANIC", "जैविक खेती", "Organic")
    )

    val panIndiaEducationGuides: List<FarmerEducationGuide> = listOf(
        FarmerEducationGuide(
            id = "edu_spray_timing",
            titleEn = "Golden Rules of Safe & Effective Spraying",
            titleHi = "कीटनाशक और खाद छिड़काव के 5 सुनहरे नियम",
            summaryEn = "Spraying at the wrong wind speed or midday heat wastes up to 40% of chemical cost and burns tender leaves.",
            summaryHi = "गलत समय या तेज़ हवा में छिड़काव करने से 40% तक दवा बर्बाद होती है और पत्तियां झुलस सकती हैं।",
            stepsEn = listOf(
                "Spray early morning (6–9 AM) after dew dries or late afternoon (4–6 PM).",
                "Check Weather tab first — avoid spraying if wind exceeds 15 km/h or rain probability is above 50%.",
                "Always walk perpendicular/downwind and use clean water with correct flat-fan or hollow-cone nozzle.",
                "Never mix incompatible fungicides, insecticides, and foliar nutrients without a small jar test."
            ),
            stepsHi = listOf(
                "ओस सूखने के बाद सुबह 6–9 बजे या शाम 4–6 बजे ही छिड़काव करें।",
                "छिड़काव से पहले मौसम टैब देखें — 15 किमी/घंटा से तेज़ हवा या 50%+ बारिश की संभावना में स्प्रे टालें।",
                "साफ पानी और सही नोज़ल का उपयोग करें तथा हवा की दिशा में चलकर स्प्रे करें।",
                "बिना जांच किए दो या अधिक दवाओं को एक टंकी में न मिलाएं।"
            ),
            impactBadgeEn = "Saves 25–40% spray cost",
            impactBadgeHi = "25–40% दवा खर्च बचत",
            tag = "SPRAY SAFETY"
        ),
        FarmerEducationGuide(
            id = "edu_soil_testing",
            titleEn = "Soil Testing Saves 20–30% Fertilizer Cost",
            titleHi = "मिट्टी जांच से खाद खर्च में 20–30% बचत",
            summaryEn = "Test your soil every 2 years via Soil Health Card before buying DAP and Urea to prevent overuse and boost root health.",
            summaryHi = "डीएपी और यूरिया खरीदने से पहले हर 2 साल में मिट्टी जांच कराएं, इससे अनावश्यक खर्च घटता है और उपज बढ़ती है।",
            stepsEn = listOf(
                "Collect soil from 8–10 spots in a Z-pattern across your field at 15 cm (6 inch) depth using a V-cut.",
                "Avoid sampling near bunds, manure heaps, trees, or immediately after fertilizer application.",
                "Mix samples on a clean cloth, dry in shade, and submit 500g to your nearest KVK or District Soil Lab.",
                "Enter the N-P-K recommendations directly in AlphaAgritech's Fertilizer Calculator."
            ),
            stepsHi = listOf(
                "खेत में 8–10 स्थानों से 'Z' आकार में 15 सेमी (6 इंच) गहराई से V-कट में मिट्टी का नमूना लें।",
                "मेड़, खाद के ढेर या पेड़ के नीचे से नमूना न लें।",
                "सभी नमूनों को मिलाकर छांव में सुखाएं और 500 ग्राम मिट्टी KVK या जिला प्रयोगशाला में दें।",
                "रिपोर्ट के अनुसार N-P-K मात्रा हमारे उर्वरक कैलकुलेटर में डालकर सही बोरी निकालें।"
            ),
            impactBadgeEn = "Saves ₹1,500–₹3,000/acre",
            impactBadgeHi = "₹1,500–₹3,000/एकड़ बचत",
            tag = "SOIL HEALTH"
        ),
        FarmerEducationGuide(
            id = "edu_seed_treatment",
            titleEn = "Seed Treatment Prevents Early Wilt & Root Rot",
            titleHi = "बीजोपचार से उकठा व जड़ सड़न से बचाव",
            summaryEn = "Treating seeds with Trichoderma (5–10 g/kg seed) or approved fungicide costs under ₹150/acre and protects seedlings for 30 days.",
            summaryHi = "बुवाई से पहले ट्राइकोडर्मा (5–10 ग्राम/किग्रा बीज) से बीजोपचार करने पर ₹150 से कम खर्च में फसल 30 दिन रोगमुक्त रहती है।",
            stepsEn = listOf(
                "Follow FIR sequence: Fungicide first, Insecticide second, and Rhizobium/Bio-fertilizer last.",
                "For organic/pulses: coat moistened seeds with Trichoderma viride (8–10 g/kg) and dry in shade for 30 minutes.",
                "Never dry bio-treated seeds in direct harsh sunlight and sow within 24 hours."
            ),
            stepsHi = listOf(
                "हमेशा FIR क्रम अपनाएं: पहले फफूंदनाशी (F), फिर कीटनाशी (I), और अंत में राइजोबियम/जैव उर्वरक (R)।",
                "दलहन व जैविक खेती में हल्के गीले बीजों पर ट्राइकोडर्मा (8–10 ग्राम/किग्रा) मिलाकर 30 मिनट छांव में सुखाएं।",
                "उपचारित बीज को तेज़ धूप में न सुखाएं और 24 घंटे के भीतर बुवाई करें।"
            ),
            impactBadgeEn = "Under ₹150/acre • +12% stand",
            impactBadgeHi = "₹150/एकड़ • 12% बेहतर जमाव",
            tag = "CROP PROTECTION"
        ),
        FarmerEducationGuide(
            id = "edu_ipm_traps",
            titleEn = "IPM Traps: Cut Chemical Pesticide Sprays in Half",
            titleHi = "फेरोमोन व पीले ट्रैप से कीटनाशक खर्च आधा करें",
            summaryEn = "Install yellow/blue sticky traps and pheromone traps early to detect pests before outbreaks destroy yield.",
            summaryHi = "फसल में शुरुआती अवस्था में पीले/नीले चिपचिपे ट्रैप और फेरोमोन ट्रैप लगाकर कीट प्रकोप समय रहते रोकें।",
            stepsEn = listOf(
                "Place 8–10 yellow sticky traps/acre (for whitefly, aphids, jassids) slightly above crop canopy.",
                "Install 4–5 pheromone traps/acre for stem borer, fruit borer, or pink bollworm monitoring.",
                "Spray botanical Neem oil (Azadirachtin 1500 ppm @ 2–3 ml/L) as first defense before chemical sprays."
            ),
            stepsHi = listOf(
                "सफेद मक्खी व माहू के लिए फसल की ऊंचाई से थोड़ा ऊपर 8–10 पीले चिपचिपे ट्रैप प्रति एकड़ लगाएं।",
                "तना छेदक, फल छेदक व गुलाबी सुंडी की निगरानी हेतु 4–5 फेरोमोन ट्रैप प्रति एकड़ लगाएं।",
                "रासायनिक दवा से पहले नीम तेल (1500 ppm @ 2–3 मिली/लीटर) का छिड़काव करें।"
            ),
            impactBadgeEn = "Cuts 2–3 chemical sprays",
            impactBadgeHi = "2–3 रासायनिक स्प्रे बचत",
            tag = "CROP PROTECTION"
        ),
        FarmerEducationGuide(
            id = "edu_drip_irrigation",
            titleEn = "Drip Irrigation & Mulching Double Water Efficiency",
            titleHi = "ड्रिप सिंचाई व मल्चिंग से पानी की 50% बचत",
            summaryEn = "Switch vegetables, cotton, sugarcane, and orchards to drip irrigation with PDMC subsidy for uniform higher yields.",
            summaryHi = "सब्जी, कपास, गन्ना व बागवानी में सरकारी सब्सिडी (PDMC) के साथ ड्रिप सिंचाई व मल्चिंग अपनाकर अधिक गुणवत्तापूर्ण उपज पाएं।",
            stepsEn = listOf(
                "Deliver water directly to the root zone to cut evaporation and weed growth by 50%.",
                "Use venturi fertigation with water-soluble fertilizers (19:19:19, 13:0:45) for 30% higher nutrient uptake.",
                "Apply straw or silver-black plastic mulching to maintain cool soil temperature in summer."
            ),
            stepsHi = listOf(
                "सीधे जड़ों तक पानी पहुंचने से वाष्पीकरण और खरपतवार दोनों 50% तक कम होते हैं।",
                "ड्रिप के साथ घुलनशील खाद (19:19:19, 13:0:45) देने पर पोषक तत्वों का उपयोग 30% बढ़ता है।",
                "गर्मी में मिट्टी की नमी बचाने हेतु पुआल या सिल्वर-ब्लैक मल्चिंग का उपयोग करें।"
            ),
            impactBadgeEn = "50% water saved • +25% yield",
            impactBadgeHi = "50% पानी बचत • 25% अधिक उपज",
            tag = "WATER SAVING"
        ),
        FarmerEducationGuide(
            id = "edu_smart_selling",
            titleEn = "Grading & Cross-Mandi Price Check Boosts Profit",
            titleHi = "ग्रेडिंग व मंडी भाव तुलना से प्रति क्विंटल अधिक लाभ",
            summaryEn = "Compare modal rates across nearby mandis, sun-dry to safe moisture, and clean/grade produce before transport.",
            summaryHi = "अनाज को सही नमी तक सुखाकर साफ-सफाई (ग्रेडिंग) करें और आसपास की मंडियों के भाव तुलना कर बेचें।",
            stepsEn = listOf(
                "Check today's nearby Mandi rates in AlphaAgritech before booking transport.",
                "Dry cereals/pulses to 12–14% moisture and remove chaff/broken grains — traders pay ₹150–₹400/Qtl extra.",
                "If harvest-time rates dip below MSP, consider WDRA warehouse storage or direct buyer listing in Marketplace."
            ),
            stepsHi = listOf(
                "गाड़ी बुक करने से पहले AlphaAgritech के मंडी टैब में आसपास की मंडियों का मॉडल भाव देखें।",
                "अनाज/दलहन को 12–14% नमी तक सुखाएं और कचरा हटाएं — साफ ग्रेड उपज पर ₹150–₹400/क्विंटल अधिक मिलता है।",
                "कटाई के समय भाव कम हों तो गोदाम भंडारण या सीधे मार्केटप्लेस में 1-से-1 बिक्री विकल्प आज़माएं।"
            ),
            impactBadgeEn = "+₹150–₹400/Qtl higher rate",
            impactBadgeHi = "+₹150–₹400/क्विंटल अतिरिक्त भाव",
            tag = "SMART SELLING"
        ),
        FarmerEducationGuide(
            id = "edu_jeevamrut_organic",
            titleEn = "Low-Cost Compost & Jeevamrut for Living Soil",
            titleHi = "कम खर्च में केंचुआ खाद व जीवामृत से उपजाऊ मिट्टी",
            summaryEn = "Enriching soil organic carbon with well-rotted FYM, vermicompost, or Jeevamrut improves water holding and earthworm activity.",
            summaryHi = "सड़ी गोबर खाद, वर्मीकम्पोस्ट या जीवामृत से मिट्टी का जैविक कार्बन, जल धारण क्षमता और केंचुओं की संख्या बढ़ती है।",
            stepsEn = listOf(
                "Prepare 200 L Jeevamrut: mix 10 kg fresh cow dung, 10 L cow urine, 2 kg jaggery, 2 kg pulse flour, and a handful of bund soil.",
                "Stir clockwise twice daily in shade for 48–72 hours; apply with irrigation water @ 200 L/acre every 15–21 days.",
                "Always use fully decomposed FYM (never raw dung) to avoid white grub and termite problems."
            ),
            stepsHi = listOf(
                "200 लीटर जीवामृत हेतु: 10 किग्रा ताज़ा देसी गोबर, 10 लीटर गोमूत्र, 2 किग्रा गुड़, 2 किग्रा बेसन और एक मुट्ठी मेड़ की मिट्टी मिलाएं।",
                "छांव में 48–72 घंटे तक दिन में दो बार घड़ी की दिशा में चलाएं और सिंचाई के पानी के साथ प्रति एकड़ चलाएं।",
                "सफेद लट व दीमक से बचने के लिए हमेशा पूरी तरह सड़ी हुई गोबर खाद का ही उपयोग करें।"
            ),
            impactBadgeEn = "Boosts soil organic carbon",
            impactBadgeHi = "मिट्टी की उर्वरा शक्ति बढ़ाए",
            tag = "ORGANIC"
        )
    )
}
