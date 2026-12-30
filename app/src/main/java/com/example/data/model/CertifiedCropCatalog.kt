package com.example.data.model

/**
 * Certified Indian Crop Knowledge Catalog based on ICAR Research Institutes
 * (IIWBR, NRRI, IIMR, IIPR, DRMR, IISR, DGR, IIHR, CPRI, DOGR, CICR, CISH, NRCB)
 * and State Agricultural University (SAU) Packages of Practices.
 *
 * All string lengths strictly respect Firestore validation rules in firestore.rules.
 */
object CertifiedCropCatalog {

    private val legacySeedIntros: Set<String> = setOf(
        "Wheat is India's most important Rabi cereal crop, grown extensively across Uttar Pradesh, Punjab, Haryana, and Madhya Pradesh.",
        "Paddy is the staple Kharif crop of India, cultivated in high-rainfall and irrigated regions nationwide.",
        "Chickpea is India's largest pulse crop, fixing atmospheric nitrogen and thriving even under conserved moisture.",
        "High-value vegetable crop grown year-round across India with strong market demand and high profitability.",
        "Mustard is the leading Rabi oilseed crop of Northern and Western India, requiring minimal irrigation.",
        "Major cash crop supporting millions of farmers in UP, Maharashtra, Karnataka, and Tamil Nadu.",
        "India's king of fruits with iconic varieties like Alphonso, Dasheri, Langra, Kesar, and Banganapalli.",
        "High-value rhizome spice crop rich in curcumin with strong domestic and export demand."
    )

    val fieldCropGuides: List<CropGuide> = listOf(
        // 1. WHEAT (ICAR-IIWBR, Karnal)
        CropGuide(
            id = "wheat_rabi",
            categoryId = "cereals",
            cropNameEn = "Wheat",
            cropNameHi = "गेहूं",
            introductionEn = "• Botanical Name: Triticum aestivum (Rabi Cereal)\n" +
                "• Crop Duration: 120–140 days (timely) | 105–115 days (late)\n" +
                "• Major States: UP, MP, Punjab, Haryana, Rajasthan, Bihar, Gujarat\n" +
                "• Certified Varieties: HD-2967, DBW-187 (Karan Vandana), DBW-303, HD-3086, PBW-826, HI-1544 (Central India)\n" +
                "• Certified Source: ICAR-IIWBR, Karnal",
            introductionHi = "• वानस्पतिक नाम: Triticum aestivum (रबी अनाज)\n" +
                "• फसल अवधि: 120–140 दिन (समय पर) | 105–115 दिन (पछेती)\n" +
                "• प्रमुख राज्य: उत्तर प्रदेश, मध्य प्रदेश, पंजाब, हरियाणा, राजस्थान, बिहार, गुजरात\n" +
                "• प्रमाणित किस्में: HD-2967, DBW-187 (करण वंदना), DBW-303, HD-3086, PBW-826, HI-1544\n" +
                "• प्रमाणित स्रोत: ICAR-IIWBR, करनाल",
            climateEn = "• Germination: 20–25°C ideal soil temperature.\n" +
                "• Tillering & Growth: Cool dry winter (14–20°C) produces strong tillers.\n" +
                "• Grain Filling: Warm sunny weather (23–28°C); temperatures above 32°C in March cause grain shrivelling.\n" +
                "• Annual Rainfall Need: 350–500 mm (mostly irrigated in India).",
            climateHi = "• अंकुरण: 20–25°C तापमान सर्वोत्तम रहता है।\n" +
                "• कल्ले निकलना: ठंडा व शुष्क मौसम (14–20°C) अधिक कल्ले बनाता है।\n" +
                "• दाने भरना: साफ धूप व 23–28°C तापमान उपयुक्त; मार्च में 32°C से अधिक गर्मी से दाने सिकुड़ते हैं।\n" +
                "• जल आवश्यकता: 350–500 मिमी (मुख्यतः सिंचित)।",
            soilEn = "• Best Soil: Well-drained clay loam to sandy loam soil with good water-holding capacity.\n" +
                "• Ideal Soil pH: 6.5 – 7.5 (neutral).\n" +
                "• Soil Tip: Avoid waterlogged or highly alkaline soils; get Soil Health Card tested before sowing.",
            soilHi = "• उपयुक्त मिट्टी: अच्छी जल निकासी वाली दोमट या मटियार दोमट मिट्टी।\n" +
                "• आदर्श pH मान: 6.5 – 7.5 (उदासीन)।\n" +
                "• सलाह: जलभराव या अधिक क्षारीय भूमि से बचें और मृदा स्वास्थ्य कार्ड के अनुसार खाद दें।",
            sowingSeasonEn = "• Timely Irrigated: 1 Nov – 25 Nov (best yield)\n" +
                "• Late Irrigated: 26 Nov – 20 Dec\n" +
                "• Rainfed / Central Zone: Mid-Oct – 10 Nov",
            sowingSeasonHi = "• समय पर सिंचित: 1 से 25 नवंबर (सर्वाधिक उपज)\n" +
                "• पछेती सिंचित: 26 नवंबर से 20 दिसंबर\n" +
                "• असिंचित / मध्य भारत: मध्य अक्टूबर से 10 नवंबर",
            seedRequirementEn = "• Timely Irrigated: 40 kg/acre (100 kg/ha)\n" +
                "• Late Sown / Rainfed: 50 kg/acre (125 kg/ha)\n" +
                "• Certified Seed Treatment: Treat with Carboxin 37.5% + Thiram 37.5% @ 2 g/kg seed (loose smut) or Trichoderma viride @ 5 g/kg seed.",
            seedRequirementHi = "• समय पर सिंचित: 40 किग्रा/एकड़ (100 किग्रा/हे.)\n" +
                "• पछेती / असिंचित: 50 किग्रा/एकड़ (125 किग्रा/हे.)\n" +
                "• प्रमाणित बीजोपचार: कंडुआ रोग से बचाव हेतु कार्बोक्सिन + थायरम 2 ग्राम/किग्रा या ट्राइकोडर्मा 5 ग्राम/किग्रा बीज से उपचार करें।",
            cultivationEn = "• Land Prep: 1 deep ploughing + 2 harrowings + planking, or direct Zero-Till / Happy Seeder sowing after paddy.\n" +
                "• Spacing: Row-to-row 20–22.5 cm (timely) or 15–18 cm (late); sowing depth 4–5 cm.\n" +
                "• Weed Control: Keep field weed-free for first 30–45 days. Watch for Phalaris minor (Mandusi/Gulli Danda) and Bathua; use 1 hand hoeing or KVK-recommended post-emergence herbicide at 30–35 DAS.",
            cultivationHi = "• खेत तैयारी: 1 गहरी जुताई, 2 बार हैरो व पाटा लगाएं; धान के बाद जीरो-टिल या हैप्पी सीडर से सीधी बुवाई भी उत्तम है।\n" +
                "• दूरी व गहराई: कतार से कतार 20–22.5 सेमी (समय पर) या 15–18 सेमी (पछेती); गहराई 4–5 सेमी।\n" +
                "• खरपतवार नियंत्रण: बुवाई के 30–45 दिन तक खेत साफ रखें। गेहूं का मामा (मंडूसी) व बथुआ नियंत्रण हेतु निराई या 30–35 दिन पर KVK अनुशंसित उपचार करें।",
            fertilizerEn = "• ICAR Recommended Dose (Irrigated): 48:24:24 kg N:P2O5:K2O per acre (120:60:60 kg/ha).\n" +
                "• Practical Bag Guide/Acre: ~1.1 bag DAP + 0.8 bag MOP + 2.1 bags Urea (adjust per Soil Health Card).\n" +
                "• Split Timing: Apply 100% P, 100% K & 50% N as basal; remaining 50% N in 2 splits at CRI (21 DAS) and tillering (45 DAS).\n" +
                "• Micronutrient: Apply 10 kg Zinc Sulphate (21%)/acre in zinc-deficient soils.",
            fertilizerHi = "• ICAR अनुशंसित मात्रा: 48:24:24 किग्रा N:P:K प्रति एकड़ (120:60:60 किग्रा/हे.)।\n" +
                "• बोरी के अनुसार/एकड़: ~1.1 बोरी डीएपी + 0.8 बोरी एमओपी + 2.1 बोरी यूरिया।\n" +
                "• प्रयोग समय: पूरा फास्फोरस, पोटाश व आधी नाइट्रोजन बुवाई पर; शेष नाइट्रोजन पहली (21 दिन) व दूसरी सिंचाई (45 दिन) के बाद दें।\n" +
                "• सूक्ष्म पोषक तत्व: कमी वाले खेत में 10 किग्रा जिंक सल्फेट/एकड़ दें।",
            irrigationEn = "• Total Irrigations: 5–6 light irrigations (5–6 cm depth each).\n" +
                "• Most Critical Stage: Crown Root Initiation (CRI) at 21 days after sowing (never skip).\n" +
                "• Other Key Stages: Tillering (40–45 DAS), Jointing (60–65 DAS), Flowering (80–85 DAS), Milking (100 DAS), and Dough stage (115 DAS).\n" +
                "• Caution: Avoid irrigation during strong winds at grain-filling to prevent lodging.",
            irrigationHi = "• कुल सिंचाई: 5–6 हल्की सिंचाई आवश्यक।\n" +
                "• सबसे महत्वपूर्ण अवस्था: बुवाई के 21 दिन बाद ताज मूल (CRI) अवस्था — इस सिंचाई को बिल्कुल न चूकें।\n" +
                "• अन्य अवस्थाएं: कल्ले (40–45 दिन), गांठ (60–65 दिन), फूल (80–85 दिन), दूधिया (100 दिन) व दाना पकते समय (115 दिन)।\n" +
                "• सावधानी: तेज हवा चलने पर सिंचाई न करें ताकि फसल गिरे नहीं।",
            pestDiseaseEn = "• Key Diseases: Yellow Rust (stripe rust), Brown Rust, Loose Smut, Karnal Bunt.\n" +
                "• Key Pests: Aphids (Mahu) and Termites (Deemak).\n" +
                "• Certified IPM: Grow rust-resistant certified varieties (DBW-187, HD-3086). Inspect leaves weekly in Jan–Feb. Apply CIBRC-approved fungicide/neem spray only when threshold is crossed, following local KVK advice.",
            pestDiseaseHi = "• प्रमुख रोग: पीला रतुआ, भूरा रतुआ, अनावृत कंडुआ और करनाल बंट।\n" +
                "• प्रमुख कीट: माहू (चेपा) और दीमक।\n" +
                "• प्रमाणित IPM प्रबंधन: रतुआ-रोधी किस्में (DBW-187, HD-3086) बोएं। जनवरी–फरवरी में पत्तियों की नियमित जांच करें और लक्षण दिखने पर KVK की सलाह से अनुशंसित छिड़काव करें।",
            harvestingEn = "• Maturity Time: 120–135 days after sowing.\n" +
                "• Visual Signs: Straw turns golden yellow, earheads droop slightly, grains become hard and crack cleanly under teeth.\n" +
                "• Harvest Moisture: 14–16% grain moisture.\n" +
                "• Method: Harvest timely by combine or sickle to avoid shattering losses.",
            harvestingHi = "• पकने की अवधि: 120–135 दिन।\n" +
                "• पकने के लक्षण: तना व बालियां सुनहरी पीली हो जाएं और दाने सख्त हो जाएं।\n" +
                "• कटाई पर नमी: 14–16% दाने की नमी।\n" +
                "• विधि: दाने झड़ने से पहले कंबाइन या हंसिया से समय पर कटाई करें।",
            storageEn = "• Safe Moisture: Sun-dry cleanly to below 12% moisture (ICAR standard).\n" +
                "• Storage Method: Use clean, dry, airtight metal bins (Pusa Bin / Kothi) or moisture-free gunny bags placed on wooden pallets.\n" +
                "• Pest Safety: Clean old bins thoroughly before filling to prevent Khapra beetle and grain weevil.",
            storageHi = "• सुरक्षित नमी: धूप में 12% से कम नमी तक सुखाएं (ICAR मानक)।\n" +
                "• भंडारण विधि: साफ व नमी-रहित धातु की कोठी (पूसा बिन) या लकड़ी के तख्तों पर सूखी बोरियों में रखें।\n" +
                "• सुरक्षा: भंडारण से पहले पुरानी कोठी की अच्छी सफाई करें ताकि घुन व खपरा कीट न लगें।",
            estimatedExpenseEn = "• Est. Cost: ₹14,500 – ₹19,000/acre (all inputs + harvesting).\n" +
                "• ICAR Expected Yield: 18–23 quintals/acre (45–58 qtl/ha).\n" +
                "• Ref: ICAR-IIWBR & State Agriculture Universities.",
            estimatedExpenseHi = "• अनुमानित लागत: ₹14,500 – ₹19,000 प्रति एकड़।\n" +
                "• ICAR अनुमानित उपज: 18–23 क्विंटल/एकड़ (45–58 क्विं/हे.)।\n" +
                "• संदर्भ: ICAR-IIWBR व राज्य कृषि विश्वविद्यालय।",
            published = true,
            authorId = "system_seed"
        ),

        // 2. PADDY / RICE (ICAR-NRRI, Cuttack)
        CropGuide(
            id = "paddy_kharif",
            categoryId = "cereals",
            cropNameEn = "Paddy (Rice)",
            cropNameHi = "धान (चावल)",
            introductionEn = "• Botanical Name: Oryza sativa (Kharif / Rabi Staple Cereal)\n" +
                "• Crop Duration: 115–145 days (variety dependent)\n" +
                "• Major States: WB, UP, Punjab, Odisha, AP, Telangana, TN, Bihar, Chhattisgarh, Assam\n" +
                "• Certified Varieties: Pusa Basmati-1121, Pusa Basmati-1509, Swarna Sub-1 (flood-tolerant), MTU-1010, Sahbhagi Dhan (drought-tolerant), PR-126\n" +
                "• Certified Source: ICAR-NRRI, Cuttack & ICAR-IARI",
            introductionHi = "• वानस्पतिक नाम: Oryza sativa (खरीफ / रबी मुख्य अनाज)\n" +
                "• फसल अवधि: 115–145 दिन (किस्म अनुसार)\n" +
                "• प्रमुख राज्य: पश्चिम बंगाल, यूपी, पंजाब, ओडिशा, आंध्र, तेलंगाना, तमिलनाडु, बिहार, छत्तीसगढ़, असम\n" +
                "• प्रमाणित किस्में: पूसा बासमती-1121, पूसा बासमती-1509, स्वर्णा सब-1, MTU-1010, सहभागी धान, PR-126\n" +
                "• प्रमाणित स्रोत: ICAR-NRRI, कटक व ICAR-IARI",
            climateEn = "• Ideal Temperature: 21–35°C with warm humid climate and bright sunshine during flowering.\n" +
                "• Rainfall / Water: 1,000–1,500 mm rainfall or assured canal/tubewell irrigation.\n" +
                "• Sensitivity: Cold (<18°C) at flowering causes chaffy grains; heavy wind at maturity causes lodging.",
            climateHi = "• आदर्श तापमान: 21–35°C, गर्म व आर्द्र मौसम और फूल आते समय साफ धूप।\n" +
                "• वर्षा / पानी: 1,000–1,500 मिमी वर्षा या सुनिश्चित सिंचाई।\n" +
                "• सावधानी: फूल अवस्था पर ठंड (<18°C) से दाने खाली रह जाते हैं।",
            soilEn = "• Best Soil: Clayey, clay-loam, or silty-loam soil with low seepage and high water retention.\n" +
                "• Ideal Soil pH: 5.5 – 7.0 (slightly acidic to neutral).\n" +
                "• Reclamation: Use Gypsum in sodic soils as per Soil Health Card.",
            soilHi = "• उपयुक्त मिट्टी: अधिक जल धारण क्षमता वाली चिकनी या मटियार दोमट मिट्टी।\n" +
                "• आदर्श pH मान: 5.5 – 7.0।\n" +
                "• सुधार: ऊसर भूमि में मृदा परीक्षण के अनुसार जिप्सम का प्रयोग करें।",
            sowingSeasonEn = "• Kharif Nursery: Mid-May to Mid-June; Transplanting: June – July\n" +
                "• Direct Seeded Rice (DSR): 1st – 20th June\n" +
                "• Rabi / Boro (South & East India): Nov – Jan",
            sowingSeasonHi = "• खरीफ नर्सरी: मध्य मई से मध्य जून; रोपाई: जून – जुलाई\n" +
                "• सीधी बुवाई (DSR): 1 से 20 जून\n" +
                "• रबी / बोरो (दक्षिण व पूर्व भारत): नवंबर – जनवरी",
            seedRequirementEn = "• Transplanted Varieties: 8–12 kg/acre (20–30 kg/ha) for nursery.\n" +
                "• Hybrids: 6–8 kg/acre (15–20 kg/ha).\n" +
                "• Direct Seeded Rice (DSR): 8–12 kg/acre.\n" +
                "• Certified Seed Treatment: Soak seeds in Carbendazim 50% WP @ 2 g/kg seed or Pseudomonas fluorescens @ 10 g/kg seed.",
            seedRequirementHi = "• रोपाई (किस्में): 8–12 किग्रा/एकड़ (20–30 किग्रा/हे.)।\n" +
                "• संकर (हाइब्रिड): 6–8 किग्रा/एकड़ (15–20 किग्रा/हे.)।\n" +
                "• सीधी बुवाई (DSR): 8–12 किग्रा/एकड़।\n" +
                "• प्रमाणित बीजोपचार: कार्बेन्डाजिम 2 ग्राम/किग्रा या स्यूडोमोनास 10 ग्राम/किग्रा से बीज शोधन करें।",
            cultivationEn = "• Nursery: Prepare 1/10th area raised beds; transplant healthy 21–25 day old seedlings.\n" +
                "• Transplanting Spacing: 20 × 15 cm or 20 × 10 cm (2 seedlings/hill, 2–3 cm shallow depth) after puddling.\n" +
                "• DSR Option: Laser-levelled field, 20 cm row spacing; saves 25–30% water & labor.\n" +
                "• Weed Control: First 30–40 days are critical; use Cono-weeder / hand weeding at 20 & 40 DAT.",
            cultivationHi = "• नर्सरी: 1/10 क्षेत्र में उठी क्यारियां बनाएं; 21–25 दिन की स्वस्थ पौध रोपें।\n" +
                "• रोपाई दूरी: कद्दू (पडलिंग) के बाद 20 × 15 सेमी या 20 × 10 सेमी पर 2 पौधे/स्थान (2–3 सेमी गहराई) रोपें।\n" +
                "• सीधी बुवाई (DSR): लेजर समतल खेत में 20 सेमी कतार दूरी से 25–30% पानी व मजदूरी बचती है।\n" +
                "• खरपतवार: शुरुआती 30–40 दिन में कोनो-वीडर या निराई से खेत साफ रखें।",
            fertilizerEn = "• ICAR Recommended Dose (HYV): 40–48 kg N, 20–24 kg P2O5, 16–20 kg K2O per acre (100–120:50–60:40–50 kg/ha).\n" +
                "• Hybrids: Up to 60:24:24 kg NPK/acre.\n" +
                "• Split Schedule: Apply full P, full K & 1/3 N as basal; remaining N in 2 splits at active tillering (25 DAT) & panicle initiation (45 DAT).\n" +
                "• Khaira Prevention: Apply 10 kg Zinc Sulphate (21%)/acre.",
            fertilizerHi = "• ICAR अनुशंसित मात्रा (HYV): 40–48 किग्रा N, 20–24 किग्रा P, 16–20 किग्रा K प्रति एकड़ (100–120:50–60:40–50 किग्रा/हे.)।\n" +
                "• विभाजन: पूरा P, K और 1/3 N रोपाई पर; शेष N कल्ले फूटने (25 दिन) और बाली बनते समय (45 दिन) दें।\n" +
                "• खैरा रोग बचाव: प्रति एकड़ 10 किग्रा जिंक सल्फेट अवश्य डालें।",
            irrigationEn = "• Alternate Wetting & Drying (AWD): Keep 2–5 cm shallow standing water from transplanting to dough stage; avoid deep flooding.\n" +
                "• Critical Stages: Active tillering, panicle initiation, flowering, and grain filling.\n" +
                "• Pre-Harvest Drain: Drain standing water 10–12 days before harvest for uniform ripening.",
            irrigationHi = "• जल प्रबंधन (AWD): रोपाई से दाने भरने तक खेत में 2–5 सेमी हल्का पानी रखें; अधिक गहरा पानी न भरें।\n" +
                "• मुख्य अवस्थाएं: कल्ले निकलना, बाली बनना, फूल आना और दाने भरना।\n" +
                "• कटाई से पहले: समान पकने हेतु कटाई से 10–12 दिन पहले पानी निकाल दें।",
            pestDiseaseEn = "• Key Pests: Yellow Stem Borer, Brown Plant Hopper (BPH), Leaf Folder.\n" +
                "• Key Diseases: Rice Blast, Bacterial Leaf Blight (BLB), Sheath Blight, False Smut.\n" +
                "• Certified IPM: Install 3–4 pheromone traps/acre for stem borer, avoid excess Urea (triggers BPH & blast), leave 30 cm alleyways every 2 m for aeration, and use KVK-advised CIBRC sprays only above ETL.",
            pestDiseaseHi = "• प्रमुख कीट: पीला तना छेदक, भूरा माहू (BPH), पत्ता लपेटक।\n" +
                "• प्रमुख रोग: झोंका (ब्लास्ट), जीवाणु झुलसा (BLB), शीथ ब्लाइट, हल्दिया रोग।\n" +
                "• प्रमाणित IPM: 3–4 फेरोमोन ट्रैप/एकड़ लगाएं, यूरिया की अधिक मात्रा से बचें, हवा हेतु 2 मीटर पर 30 सेमी रास्ता छोड़ें।",
            harvestingEn = "• Maturity Signs: 80–85% panicles turn golden straw-colored and lower grains turn firm.\n" +
                "• Harvest Moisture: 20–22% moisture for minimal grain cracking during milling.\n" +
                "• Threshing: Thresh promptly to avoid grain discoloration.",
            harvestingHi = "• पकने के लक्षण: 80–85% बालियां सुनहरी हो जाएं और निचले दाने सख्त हो जाएं।\n" +
                "• कटाई नमी: 20–22% नमी पर कटाई करने से मिलिंग में चावल कम टूटता है।\n" +
                "• मड़ाई: कटाई के तुरंत बाद साफ मड़ाई करें।",
            storageEn = "• Safe Moisture: Dry paddy gradually in sun/shade to 12–13% moisture (11–12% for seed).\n" +
                "• Storage: Store in clean dry bags on dunnage/pallets inside rodent-proof ventilated godowns.",
            storageHi = "• सुरक्षित नमी: भंडारण हेतु 12–13% (बीज हेतु 11–12%) नमी तक सुखाएं।\n" +
                "• भंडारण: सूखी बोरियों को लकड़ी के तख्तों पर हवादार और चूहा-रहित गोदाम में रखें।",
            estimatedExpenseEn = "• Est. Cost: ₹16,500 – ₹22,500/acre.\n" +
                "• ICAR Expected Yield: 20–26 quintals/acre (50–65 qtl/ha); Basmati: 16–20 qtl/acre.\n" +
                "• Ref: ICAR-NRRI, Cuttack & SAUs.",
            estimatedExpenseHi = "• अनुमानित लागत: ₹16,500 – ₹22,500 प्रति एकड़।\n" +
                "• ICAR अनुमानित उपज: 20–26 क्विंटल/एकड़ (बासमती: 16–20 क्विंटल/एकड़)।\n" +
                "• संदर्भ: ICAR-NRRI, कटक व राज्य कृषि विश्वविद्यालय।",
            published = true,
            authorId = "system_seed"
        ),

        // 3. MAIZE (ICAR-IIMR, Ludhiana)
        CropGuide(
            id = "maize_all",
            categoryId = "cereals",
            cropNameEn = "Maize (Makka)",
            cropNameHi = "मक्का",
            introductionEn = "• Botanical Name: Zea mays (Kharif, Rabi & Spring Cereal)\n" +
                "• Crop Duration: 90–110 days (Kharif) | 125–140 days (Rabi)\n" +
                "• Major States: Karnataka, MP, Maharashtra, Bihar, Rajasthan, Telangana, UP, HP\n" +
                "• Certified Varieties: PMH-1, DHM-117, HQPM-1 (Quality Protein), Pusa Vivek QPM-9, DKC/ICAR single-cross hybrids\n" +
                "• Certified Source: ICAR-IIMR, Ludhiana",
            introductionHi = "• वानस्पतिक नाम: Zea mays (खरीफ, रबी व जायद अनाज)\n" +
                "• फसल अवधि: 90–110 दिन (खरीफ) | 125–140 दिन (रबी)\n" +
                "• प्रमुख राज्य: कर्नाटक, मध्य प्रदेश, महाराष्ट्र, बिहार, राजस्थान, तेलंगाना, यूपी, हिमाचल\n" +
                "• प्रमाणित किस्में: PMH-1, DHM-117, HQPM-1 (प्रोटीन युक्त), पूसा विवेक QPM-9\n" +
                "• प्रमाणित स्रोत: ICAR-IIMR, लुधियाना",
            climateEn = "• Germination: 18–25°C; Active Growth: 24–32°C.\n" +
                "• Rainfall: 500–750 mm well-distributed rainfall.\n" +
                "• Sensitivity: Very sensitive to waterlogging in first 30 days and heat stress (>38°C) during tasseling/silking.",
            climateHi = "• तापमान: अंकुरण हेतु 18–25°C और बढ़वार हेतु 24–32°C उपयुक्त।\n" +
                "• वर्षा: 500–750 मिमी संतुलित बारिश।\n" +
                "• सावधानी: शुरुआती 30 दिन में जलभराव व फूल समय 38°C से अधिक गर्मी से नुकसान होता है।",
            soilEn = "• Best Soil: Deep, fertile, well-drained sandy loam to silt loam soil rich in organic matter.\n" +
                "• Ideal Soil pH: 5.5 – 7.5.\n" +
                "• Drainage: Raised bed / ridge planting is strongly recommended in Kharif to prevent water stagnation.",
            soilHi = "• उपयुक्त मिट्टी: गहरी, उपजाऊ और जल निकास वाली बलुई दोमट या दोमट मिट्टी।\n" +
                "• आदर्श pH मान: 5.5 – 7.5।\n" +
                "• जल निकास: खरीफ में मेड़ (रिज) पर बुवाई करने से पानी भरने का खतरा खत्म होता है।",
            sowingSeasonEn = "• Kharif: Mid-June to Mid-July (with monsoon onset)\n" +
                "• Rabi (Bihar, AP, TS, TN): Mid-Oct to Mid-Nov\n" +
                "• Spring / Zaid: Feb – Mid-March",
            sowingSeasonHi = "• खरीफ: मध्य जून से मध्य जुलाई\n" +
                "• रबी (बिहार, आंध्र, तेलंगाना): मध्य अक्टूबर से मध्य नवंबर\n" +
                "• बसंत / जायद: फरवरी से मध्य मार्च",
            seedRequirementEn = "• Grain Hybrids: 7–8 kg/acre (18–20 kg/ha).\n" +
                "• Sweet Corn / Popcorn: 4–5 kg/acre (10–12 kg/ha).\n" +
                "• Certified Seed Treatment: Treat with Metalaxyl/Thiram or Trichoderma as per KVK advice against seed rot & downy mildew.",
            seedRequirementHi = "• दाना हाइब्रिड: 7–8 किग्रा/एकड़ (18–20 किग्रा/हे.)।\n" +
                "• स्वीट कॉर्न / पॉपकॉर्न: 4–5 किग्रा/एकड़ (10–12 किग्रा/हे.)।\n" +
                "• बीजोपचार: बीज सड़न व तुलासिता रोग से बचाव हेतु अनुशंसित फफूंदनाशी से बीजोपचार करें।",
            cultivationEn = "• Land Prep: 1 deep ploughing + 2 harrowings; make 60 cm ridges/raised beds in Kharif.\n" +
                "• Spacing: 60 × 20 cm (row × plant) at 3–5 cm depth for ~33,000 plants/acre.\n" +
                "• Earthing Up: Perform light earthing-up at knee-high stage (30–35 DAS) to prevent lodging.\n" +
                "• Weed Control: Keep weed-free for first 35–40 days by inter-cultivation or 2 hand weedings.",
            cultivationHi = "• खेत तैयारी: 1 गहरी जुताई व 2 हैरो के बाद खरीफ में 60 सेमी पर मेड़ बनाएं।\n" +
                "• दूरी व गहराई: 60 × 20 सेमी दूरी व 3–5 सेमी गहराई पर बुवाई करें।\n" +
                "• मिट्टी चढ़ाना: 30–35 दिन (घुटने तक ऊंचाई) पर जड़ों पर मिट्टी चढ़ाएं ताकि पौधे न गिरें।\n" +
                "• खरपतवार: शुरुआती 35–40 दिन तक निराई-गुड़ाई से खेत साफ रखें।",
            fertilizerEn = "• ICAR Recommended Dose (Hybrids): 48–60 kg N, 24 kg P2O5, 16–24 kg K2O per acre (120–150:60:40–60 kg/ha) + 4–5 tonnes FYM.\n" +
                "• Split Nitrogen: 25% basal + 25% at 4-leaf stage + 25% at knee-high (30–35 DAS) + 25% at tasseling.\n" +
                "• Micronutrient: 10 kg Zinc Sulphate/acre basal.",
            fertilizerHi = "• ICAR अनुशंसित मात्रा: 48–60 किग्रा N, 24 किग्रा P, 16–24 किग्रा K प्रति एकड़ (120–150:60:40–60 किग्रा/हे.) + 4–5 टन गोबर खाद।\n" +
                "• नाइट्रोजन विभाजन: 4 भागों में — बुवाई, 4-पत्ती, घुटने की अवस्था व नर मंजरी निकलते समय।\n" +
                "• सूक्ष्म तत्व: 10 किग्रा जिंक सल्फेट/एकड़ बुवाई के समय।",
            irrigationEn = "• Critical Stages: Young seedling, Knee-high (30–35 DAS), Flowering/Tasseling & Silking (most critical — water stress cuts yield up to 40%), and Grain filling.\n" +
                "• Kharif: Drain excess rainwater promptly; irrigate during dry spells.\n" +
                "• Rabi: 5–6 irrigations at 15–20 day intervals.",
            irrigationHi = "• महत्वपूर्ण अवस्थाएं: अंकुरण, घुटने की ऊंचाई (30–35 दिन), फूल/रेशे निकलना (सबसे संवेदनशील) और दाना भरना।\n" +
                "• खरीफ: जल निकास जरूरी; सूखे अंतराल में सिंचाई करें।\n" +
                "• रबी: 15–20 दिन के अंतराल पर 5–6 सिंचाई करें।",
            pestDiseaseEn = "• Key Pests: Fall Armyworm (FAW - Spodoptera frugiperda), Spotted Stem Borer (Chilo partellus).\n" +
                "• Key Diseases: Turcicum Leaf Blight, Banded Leaf & Sheath Blight, Downy Mildew.\n" +
                "• Certified IPM (ICAR-IIMR): Install 4–5 FAW pheromone traps/acre, scout whorl leaves weekly, spray Neem/Azadirachtin or ICAR-recommended whorl treatment early.",
            pestDiseaseHi = "• प्रमुख कीट: फॉल आर्मीवर्म (FAW) और तना छेदक।\n" +
                "• प्रमुख रोग: पत्ती झुलसा, शीथ ब्लाइट और तुलासिता रोग।\n" +
                "• प्रमाणित IPM: 4–5 FAW फेरोमोन ट्रैप/एकड़ लगाएं, गोभ (पोंगे) की साप्ताहिक जांच करें और शुरुआती अवस्था में नीम या KVK अनुशंसित उपचार करें।",
            harvestingEn = "• Maturity Signs: Outer husk dries and turns pale brown, grains become hard with a black layer at kernel base.\n" +
                "• Harvest Moisture: 20–25% for cobs; shell only after drying cobs to 14–15% moisture.",
            harvestingHi = "• पकने के लक्षण: भुट्टे का छिलका सूखकर भूरा हो जाए और दाने सख्त हो जाएं।\n" +
                "• कटाई व दाना निकालना: 20–25% नमी पर भुट्टे तोड़ें और 14–15% नमी तक सुखाकर दाने निकालें।",
            storageEn = "• Safe Moisture: Dry shelled grain to below 12% moisture to prevent aflatoxin fungus.\n" +
                "• Storage: Keep in clean airtight hermetic bags or metal bins away from moisture.",
            storageHi = "• सुरक्षित नमी: फफूंद (एफ्लाटॉक्सिन) से बचाव हेतु दाने को 12% से कम नमी तक सुखाएं।\n" +
                "• भंडारण: एयरटाइट हर्मेटिक बैग या सूखी धातु की कोठी में रखें।",
            estimatedExpenseEn = "• Est. Cost: ₹13,000 – ₹17,500/acre.\n" +
                "• ICAR Expected Yield: 20–26 quintals/acre (Kharif) | 28–34 qtl/acre (Rabi hybrids).\n" +
                "• Ref: ICAR-IIMR, Ludhiana.",
            estimatedExpenseHi = "• अनुमानित लागत: ₹13,000 – ₹17,500 प्रति एकड़।\n" +
                "• ICAR अनुमानित उपज: 20–26 क्विंटल/एकड़ (खरीफ) | 28–34 क्विंटल/एकड़ (रबी)।\n" +
                "• संदर्भ: ICAR-IIMR, लुधियाना।",
            published = true,
            authorId = "system_seed"
        ),

        // 4. CHICKPEA / CHANA (ICAR-IIPR, Kanpur)
        CropGuide(
            id = "chana_pulses",
            categoryId = "pulses",
            cropNameEn = "Chickpea (Chana)",
            cropNameHi = "चना",
            introductionEn = "• Botanical Name: Cicer arietinum (India's #1 Rabi Pulse)\n" +
                "• Crop Duration: 105–130 days (fixes atmospheric Nitrogen in soil)\n" +
                "• Major States: MP, Maharashtra, Rajasthan, UP, Karnataka, Gujarat, AP\n" +
                "• Certified Varieties: Desi: JG-11, JG-16, JAKI-9218, RVG-202, Pusa-372, GNG-1958 | Kabuli: Pusa Chamatkar (BG-1053), KAK-2\n" +
                "• Certified Source: ICAR-IIPR, Kanpur",
            introductionHi = "• वानस्पतिक नाम: Cicer arietinum (भारत की सबसे प्रमुख रबी दलहन)\n" +
                "• फसल अवधि: 105–130 दिन (मिट्टी में प्राकृतिक नाइट्रोजन बढ़ाता है)\n" +
                "• प्रमुख राज्य: मध्य प्रदेश, महाराष्ट्र, राजस्थान, यूपी, कर्नाटक, गुजरात, आंध्र प्रदेश\n" +
                "• प्रमाणित किस्में: देसी: JG-11, JG-16, JAKI-9218, RVG-202, पूसा-372 | काबुली: पूसा चमत्कार, KAK-2\n" +
                "• प्रमाणित स्रोत: ICAR-IIPR, कानपुर",
            climateEn = "• Ideal Temperature: Mild cool dry winter (15–25°C) during growth and 25–30°C at maturity.\n" +
                "• Weather Risks: Heavy winter rain, cloudy weather, or frost during flowering causes flower drop and Ascochyta blight.",
            climateHi = "• आदर्श तापमान: बढ़वार हेतु 15–25°C और पकते समय 25–30°C शुष्क मौसम।\n" +
                "• मौसम जोखिम: फूल आते समय अधिक वर्षा, बादल या पाला नुकसानदेह होता है।",
            soilEn = "• Best Soil: Well-drained sandy loam to medium black (Vertisol) soil.\n" +
                "• Ideal Soil pH: 6.0 – 7.5.\n" +
                "• Caution: Highly sensitive to waterlogging and soil salinity.",
            soilHi = "• उपयुक्त मिट्टी: अच्छी जल निकासी वाली बलुई दोमट से मध्यम काली मिट्टी।\n" +
                "• आदर्श pH मान: 6.0 – 7.5।\n" +
                "• सावधानी: जलभराव और लवणीय भूमि में फसल खराब हो जाती है।",
            sowingSeasonEn = "• Rainfed (Conserved Moisture): 1st Oct – 25th Oct\n" +
                "• Irrigated Timely: 20th Oct – 15th Nov\n" +
                "• Late Sown (North India): Up to 30th Nov",
            sowingSeasonHi = "• असिंचित: 1 से 25 अक्टूबर\n" +
                "• सिंचित (समय पर): 20 अक्टूबर से 15 नवंबर\n" +
                "• पछेती (उत्तर भारत): 30 नवंबर तक",
            seedRequirementEn = "• Desi Chickpea: 30–32 kg/acre (75–80 kg/ha).\n" +
                "• Bold Kabuli: 40 kg/acre (100 kg/ha).\n" +
                "• Certified Seed Treatment (FIR Method): Fungicide (Carbendazim+Thiram 2 g/kg or Trichoderma 5 g/kg) -> Insecticide (if needed) -> Rhizobium + PSB biofertilizer (200 g/10 kg seed) in shade.",
            seedRequirementHi = "• देसी चना: 30–32 किग्रा/एकड़ (75–80 किग्रा/हे.)।\n" +
                "• काबुली चना: 40 किग्रा/एकड़ (100 किग्रा/हे.)।\n" +
                "• प्रमाणित FIR बीजोपचार: पहले फफूंदनाशी/ट्राइकोडर्मा (5 ग्राम/किग्रा), फिर छाया में राइजोबियम व पीएसबी कल्चर से उपचार करें।",
            cultivationEn = "• Land Prep: 1 deep ploughing + 1–2 harrowings; keep cloddy/rough tilth (not too fine) for good root aeration.\n" +
                "• Spacing & Depth: 30 × 10 cm (Desi) or 40 × 10 cm (Kabuli); sow 6–8 cm deep to reach moisture.\n" +
                "• Nipping: Lightly nip apical buds at 30–35 DAS (before flowering) for extra branching.\n" +
                "• Weed Control: 1–2 hand weedings at 25 and 45 DAS.",
            cultivationHi = "• खेत तैयारी: 1 गहरी जुताई व 1–2 हैरो; मिट्टी थोड़ी ढेलेदार रखें ताकि जड़ों को हवा मिले।\n" +
                "• दूरी व गहराई: 30 × 10 सेमी (देसी) या 40 × 10 सेमी (काबुली); 6–8 सेमी गहराई पर बुवाई।\n" +
                "• खुटाई (निपिंग): 30–35 दिन पर ऊपरी कोपल हल्की तोड़ने से शाखाएं व फलियां बढ़ती हैं।\n" +
                "• खरपतवार: 25 व 45 दिन पर निराई-गुड़ाई करें।",
            fertilizerEn = "• ICAR Recommended Dose: 8 kg N, 16–24 kg P2O5, 8 kg K2O + 8 kg Sulphur per acre (20:40–60:20 kg/ha) as full basal dose.\n" +
                "• Practical Bag Guide/Acre: ~1 bag DAP (or 2.5 bags SSP which also supplies Sulphur) + 15 kg MOP.\n" +
                "• Foliar Boost: 2% Urea or DAP spray at pod initiation improves pod filling in rainfed crops.",
            fertilizerHi = "• ICAR अनुशंसित मात्रा: 8 किग्रा N, 16–24 किग्रा P, 8 किग्रा K और 8 किग्रा सल्फर प्रति एकड़ (20:40–60:20 किग्रा/हे.) बुवाई पर।\n" +
                "• व्यावहारिक खाद/एकड़: ~1 बोरी डीएपी (या 2.5 बोरी एसएसपी जिससे सल्फर भी मिले) + 15 किग्रा एमओपी।\n" +
                "• पर्ण छिड़काव: असिंचित फसल में फली बनते समय 2% यूरिया/डीएपी का छिड़काव लाभकारी है।",
            irrigationEn = "• Water Need: Low water crop; thrives on 1–2 light irrigations (avoid excess water).\n" +
                "• Critical Stages: Pre-flowering / branching (40–45 DAS) and Pod development (70–75 DAS).\n" +
                "• Caution: Never irrigate during peak flowering or allow standing water (causes wilt).",
            irrigationHi = "• सिंचाई आवश्यकता: कम पानी की फसल; 1–2 हल्की सिंचाई पर्याप्त।\n" +
                "• मुख्य अवस्थाएं: फूल आने से पहले (40–45 दिन) और फली भरते समय (70–75 दिन)।\n" +
                "• सावधानी: पूरे फूल आते समय सिंचाई न करें और पानी न रुकने दें।",
            pestDiseaseEn = "• Major Pest: Gram Pod Borer (Helicoverpa armigera).\n" +
                "• Major Diseases: Fusarium Wilt, Dry Root Rot, Ascochyta Blight.\n" +
                "• Certified IPM (ICAR-IIPR): Grow wilt-resistant varieties (JG-11, JAKI-9218), install 5 pheromone traps/acre + 20 T-shaped bird perches/acre, spray HaNPV (250 LE/ha) or 5% NSKE at egg/young larva stage.",
            pestDiseaseHi = "• प्रमुख कीट: फली छेदक इल्ली (हेलिकोवर्पा)।\n" +
                "• प्रमुख रोग: उकठा (विल्ट), जड़ सड़न और एस्कोकाइटा झुलसा।\n" +
                "• प्रमाणित IPM: उकठा-रोधी किस्में (JG-11, JAKI-9218) बोएं, 5 फेरोमोन ट्रैप व 20 टी-आकार की खूंटियां/एकड़ लगाएं; शुरुआती अवस्था में HaNPV या 5% नीम अर्क का छिड़काव करें।",
            harvestingEn = "• Maturity: 105–125 days when leaves turn reddish-brown/yellow and 80% pods dry and rattle.\n" +
                "• Method: Harvest in morning hours to avoid pod shattering; dry on clean threshing floor.",
            harvestingHi = "• पकने की अवधि: 105–125 दिन जब पत्तियां भूरी पड़ जाएं और 80% फलियां सूख जाएं।\n" +
                "• विधि: दाने झड़ने से बचाने हेतु सुबह के समय कटाई करें।",
            storageEn = "• Safe Moisture: Sun-dry cleanly to 9–10% moisture.\n" +
                "• Storage: Store in airtight metal bins or PICS hermetic bags to protect against Pulse Beetle (Bruchid / Dhora).",
            storageHi = "• सुरक्षित नमी: 9–10% नमी तक अच्छी तरह सुखाएं।\n" +
                "• भंडारण: घुन (ढोरा) से बचाव हेतु एयरटाइट कोठी या हर्मेटिक बैग में रखें।",
            estimatedExpenseEn = "• Est. Cost: ₹9,500 – ₹13,500/acre.\n" +
                "• ICAR Expected Yield: 7–10 quintals/acre (17–25 qtl/ha).\n" +
                "• Ref: ICAR-IIPR, Kanpur.",
            estimatedExpenseHi = "• अनुमानित लागत: ₹9,500 – ₹13,500 प्रति एकड़।\n" +
                "• ICAR अनुमानित उपज: 7–10 क्विंटल/एकड़ (17–25 क्विं/हे.)।\n" +
                "• संदर्भ: ICAR-IIPR, कानपुर।",
            published = true,
            authorId = "system_seed"
        ),

        // 5. PIGEONPEA / ARHAR / TUR (ICAR-IIPR, Kanpur)
        CropGuide(
            id = "arhar_pulses",
            categoryId = "pulses",
            cropNameEn = "Pigeonpea (Arhar / Tur)",
            cropNameHi = "अरहर (तुअर)",
            introductionEn = "• Botanical Name: Cajanus cajan (Major Kharif Pulse)\n" +
                "• Crop Duration: Early (120–140 days) | Medium (160–180 days) | Long (210–240 days)\n" +
                "• Major States: Maharashtra, Karnataka, MP, UP, Gujarat, Jharkhand, Telangana\n" +
                "• Certified Varieties: UPAS-120, Pusa-992 (Early); BSMR-736, Maruti (ICP-8863), ICPL-87119 (Asha), Bahar, IPA-203\n" +
                "• Certified Source: ICAR-IIPR, Kanpur",
            introductionHi = "• वानस्पतिक नाम: Cajanus cajan (प्रमुख खरीफ दलहन)\n" +
                "• फसल अवधि: अगेती (120–140 दिन) | मध्यम (160–180 दिन) | देर (210–240 दिन)\n" +
                "• प्रमुख राज्य: महाराष्ट्र, कर्नाटक, मध्य प्रदेश, यूपी, गुजरात, झारखंड, तेलंगाना\n" +
                "• प्रमाणित किस्में: UPAS-120, पूसा-992 (अगेती); BSMR-736, मारुति, आशा (ICPL-87119), बहार, IPA-203\n" +
                "• प्रमाणित स्रोत: ICAR-IIPR, कानपुर",
            climateEn = "• Ideal Temperature: Warm moist vegetative phase (26–35°C) and dry cool flowering/ripening (18–25°C).\n" +
                "• Rainfall: 600–1,000 mm; deep taproot tolerates dry spells well.\n" +
                "• Risk: Severe frost in Dec–Jan can damage long-duration North Indian varieties.",
            climateHi = "• आदर्श तापमान: बढ़वार हेतु 26–35°C और फूल-फली के समय 18–25°C शुष्क मौसम।\n" +
                "• वर्षा: 600–1,000 मिमी; गहरी जड़ के कारण सूखा सहनशील।\n" +
                "• जोखिम: दिसंबर–जनवरी में तेज पाले से देर से पकने वाली किस्मों को नुकसान हो सकता है।",
            soilEn = "• Best Soil: Deep, well-drained sandy loam to medium black soil.\n" +
                "• Ideal Soil pH: 6.5 – 7.5.\n" +
                "• Key Requirement: Strictly avoid waterlogging; ridge-furrow planting prevents Phytophthora blight.",
            soilHi = "• उपयुक्त मिट्टी: गहरी, अच्छे जल निकास वाली बलुई दोमट या मध्यम काली मिट्टी।\n" +
                "• आदर्श pH मान: 6.5 – 7.5।\n" +
                "• सावधानी: खेत में पानी बिल्कुल न रुकने दें; मेड़ पर बुवाई अत्यंत लाभकारी है।",
            sowingSeasonEn = "• Kharif Timely: Mid-June to Mid-July (with onset of monsoon)\n" +
                "• Irrigated Pre-Monsoon (Early varieties): Late May – 15 June",
            sowingSeasonHi = "• खरीफ समय पर: मध्य जून से मध्य जुलाई (मानसून के साथ)\n" +
                "• सिंचित अगेती किस्में: मई अंत से 15 जून तक",
            seedRequirementEn = "• Early Varieties: 8–10 kg/acre (20–25 kg/ha).\n" +
                "• Medium / Long Varieties: 6–8 kg/acre (15–20 kg/ha).\n" +
                "• Certified Seed Treatment: Trichoderma viride @ 5 g/kg (or Carbendazim 2 g/kg) followed by Rhizobium + PSB culture.",
            seedRequirementHi = "• अगेती किस्में: 8–10 किग्रा/एकड़ (20–25 किग्रा/हे.)।\n" +
                "• मध्यम / देर किस्में: 6–8 किग्रा/एकड़ (15–20 किग्रा/हे.)।\n" +
                "• बीजोपचार: ट्राइकोडर्मा 5 ग्राम/किग्रा (या कार्बेन्डाजिम 2 ग्राम/किग्रा) के बाद राइजोबियम व पीएसबी से उपचार करें।",
            cultivationEn = "• Land Prep: 1 deep summer ploughing + 2 harrowings; form ridges/furrows for rainwater drainage.\n" +
                "• Spacing: Early: 45–60 × 15 cm | Medium/Long: 75–90 × 20 cm.\n" +
                "• Intercropping: Highly profitable with 2 rows of Soybean, Moong, Urad, or Groundnut between Arhar rows.\n" +
                "• Weed Control: Keep weed-free during first 45–60 days (2 hand weedings).",
            cultivationHi = "• खेत तैयारी: गर्मी में 1 गहरी जुताई व 2 हैरो; जल निकास हेतु मेड़ बनाएं।\n" +
                "• दूरी: अगेती 45–60 × 15 सेमी | मध्यम/देर 75–90 × 20 सेमी।\n" +
                "• सह-फसली खेती: अरहर की कतारों के बीच मूंग, उड़द, सोयाबीन या मूंगफली की 2 कतारें अतिरिक्त लाभ देती हैं।\n" +
                "• खरपतवार: शुरुआती 45–60 दिन में 2 बार निराई करें।",
            fertilizerEn = "• ICAR Recommended Dose: 8–10 kg N, 16–20 kg P2O5, 8 kg K2O + 8 kg Sulphur per acre (20–25:40–50:20 kg/ha) as full basal dose.\n" +
                "• Practical Guide/Acre: ~1 bag DAP (or 2.5 bags SSP) + 15 kg MOP + 5 kg Zinc Sulphate if deficient.",
            fertilizerHi = "• ICAR अनुशंसित मात्रा: 8–10 किग्रा N, 16–20 किग्रा P, 8 किग्रा K व 8 किग्रा सल्फर प्रति एकड़ (20–25:40–50:20 किग्रा/हे.) बुवाई के समय।\n" +
                "• व्यावहारिक खाद/एकड़: ~1 बोरी डीएपी (या 2.5 बोरी एसएसपी) + 15 किग्रा एमओपी।",
            irrigationEn = "• Mostly rainfed, but 2 supplemental irrigations boost yield by 30–40%:\n" +
                "• Critical Stages: 1) Flower bud initiation, 2) Pod filling stage.\n" +
                "• Caution: Ensure quick drainage during heavy monsoon rain.",
            irrigationHi = "• वर्षा आधारित फसल, पर 2 हल्की सिंचाई से उपज 30–40% तक बढ़ जाती है:\n" +
                "• मुख्य अवस्थाएं: 1) कलियां व फूल बनते समय, 2) फली भरते समय।\n" +
                "• सावधानी: बारिश में पानी की निकासी तुरंत करें।",
            pestDiseaseEn = "• Key Pests: Pod Borer (Helicoverpa), Pod Fly, Plume Moth, Maruca.\n" +
                "• Key Diseases: Fusarium Wilt, Sterility Mosaic Virus (SMV), Phytophthora Blight.\n" +
                "• Certified IPM: Choose Wilt + SMV resistant varieties (Asha, BSMR-736, IPA-203), install 4–5 pheromone traps & bird perches/acre, spray 5% NSKE at 50% flowering.",
            pestDiseaseHi = "• प्रमुख कीट: फली छेदक, फली मक्खी और प्लूम मॉथ।\n" +
                "• प्रमुख रोग: उकठा (विल्ट), बांझपन मोजैक (SMV) और फाइटोफ्थोरा झुलसा।\n" +
                "• प्रमाणित IPM: रोग-रोधी किस्में (आशा, BSMR-736, IPA-203) बोएं, 4–5 फेरोमोन ट्रैप व खूंटियां लगाएं, 50% फूल पर 5% नीम अर्क छिड़कें।",
            harvestingEn = "• Maturity Signs: 75–80% pods turn brown and dry.\n" +
                "• Method: Cut stalks 15–20 cm above ground, bundle and sun-dry for 4–5 days, then thresh cleanly.",
            harvestingHi = "• पकने के लक्षण: 75–80% फलियां भूरी व सूख जाने पर कटाई करें।\n" +
                "• विधि: पौधों को जमीन से 15–20 सेमी ऊपर काटकर 4–5 दिन सुखाएं और मड़ाई करें।",
            storageEn = "• Safe Moisture: Dry grains thoroughly to 9–10% moisture.\n" +
                "• Storage: Store in airtight metal bins or hermetic bags to prevent storage bruchids.",
            storageHi = "• सुरक्षित नमी: दानों को 9–10% नमी तक सुखाएं।\n" +
                "• भंडारण: घुन से बचाव हेतु एयरटाइट कोठी या हर्मेटिक बैग में सुरक्षित रखें।",
            estimatedExpenseEn = "• Est. Cost: ₹10,000 – ₹14,500/acre.\n" +
                "• ICAR Expected Yield: 6–9 quintals/acre (15–22 qtl/ha).\n" +
                "• Ref: ICAR-IIPR, Kanpur.",
            estimatedExpenseHi = "• अनुमानित लागत: ₹10,000 – ₹14,500 प्रति एकड़।\n" +
                "• ICAR अनुमानित उपज: 6–9 क्विंटल/एकड़ (15–22 क्विं/हे.)।\n" +
                "• संदर्भ: ICAR-IIPR, कानपुर।",
            published = true,
            authorId = "system_seed"
        ),

        // 6. MUSTARD / SARSON (ICAR-DRMR, Bharatpur)
        CropGuide(
            id = "mustard_oilseed",
            categoryId = "oilseeds",
            cropNameEn = "Mustard (Sarson)",
            cropNameHi = "सरसों",
            introductionEn = "• Botanical Name: Brassica juncea (India's #1 Rabi Oilseed)\n" +
                "• Crop Duration: 115–140 days | Oil Content: 39–42%\n" +
                "• Major States: Rajasthan, MP, Haryana, UP, Gujarat, WB, Assam\n" +
                "• Certified Varieties: RH-749, RH-725, Giriraj (DRMRIJ-31), Pusa Mustard-30 (low erucic acid), Pusa Bold, Kranti, NRCHB-101\n" +
                "• Certified Source: ICAR-DRMR, Bharatpur",
            introductionHi = "• वानस्पतिक नाम: Brassica juncea (भारत की प्रमुख रबी तिलहन)\n" +
                "• फसल अवधि: 115–140 दिन | तेल मात्रा: 39–42%\n" +
                "• प्रमुख राज्य: राजस्थान, मध्य प्रदेश, हरियाणा, यूपी, गुजरात, पश्चिम बंगाल, असम\n" +
                "• प्रमाणित किस्में: RH-749, RH-725, गिरिराज (DRMRIJ-31), पूसा मस्टर्ड-30, पूसा बोल्ड, क्रांति, NRCHB-101\n" +
                "• प्रमाणित स्रोत: ICAR-DRMR, भरतपुर",
            climateEn = "• Ideal Temperature: Cool dry winter (15–25°C) with clear sunshine during flowering and pod filling.\n" +
                "• Risks: Severe frost (<0°C) in Jan and prolonged fog/humidity invite White Rust and Aphid outbreak.",
            climateHi = "• आदर्श तापमान: ठंडा व शुष्क मौसम (15–25°C) और फूल-फली पर साफ धूप।\n" +
                "• जोखिम: जनवरी में तेज पाला व लगातार कोहरे से सफेद रतुआ और माहू का प्रकोप बढ़ता है।",
            soilEn = "• Best Soil: Light to medium well-drained loamy or sandy loam soil.\n" +
                "• Ideal Soil pH: 6.5 – 7.5.\n" +
                "• Caution: Does not tolerate standing water or heavy acidic soil.",
            soilHi = "• उपयुक्त मिट्टी: अच्छी जल निकासी वाली हल्की से मध्यम दोमट या बलुई दोमट मिट्टी।\n" +
                "• आदर्श pH मान: 6.5 – 7.5।\n" +
                "• सावधानी: जलभराव व अधिक अम्लीय मिट्टी से बचें।",
            sowingSeasonEn = "• Rainfed: 25 Sept – 15 Oct\n" +
                "• Irrigated Timely: 10 Oct – 30 Oct (best to escape Aphid peak)\n" +
                "• Late Sown: Up to 15 Nov (lower yield)",
            sowingSeasonHi = "• असिंचित: 25 सितंबर से 15 अक्टूबर\n" +
                "• सिंचित (समय पर): 10 से 30 अक्टूबर (माहू से बचाव हेतु सर्वोत्तम)\n" +
                "• पछेती: 15 नवंबर तक",
            seedRequirementEn = "• Seed Rate: 1.5 – 2.0 kg/acre (3.5 – 5.0 kg/ha).\n" +
                "• Thinning (Must-Do): Thin excess plants at 15–20 DAS to maintain 10–15 cm plant-to-plant spacing.\n" +
                "• Certified Seed Treatment: Metalaxyl 35% SD @ 6 g/kg seed (for White Rust) or Carbendazim @ 2 g/kg.",
            seedRequirementHi = "• बीज दर: 1.5 – 2.0 किग्रा/एकड़ (3.5 – 5.0 किग्रा/हे.)।\n" +
                "• विरलीकरण (जरूरी): 15–20 दिन बाद अतिरिक्त पौधे निकालकर 10–15 सेमी दूरी बनाएं।\n" +
                "• प्रमाणित बीजोपचार: सफेद रतुआ बचाव हेतु मेटालैक्सिल 6 ग्राम/किग्रा या कार्बेन्डाजिम 2 ग्राम/किग्रा से उपचार करें।",
            cultivationEn = "• Land Prep: Prepare fine, firm, moisture-conserving seedbed (2–3 harrowings + planking).\n" +
                "• Spacing & Depth: Row-to-row 30–45 cm × Plant-to-plant 10–15 cm; shallow sowing at 2–3 cm depth.\n" +
                "• Weed Control: 1 hoeing + weeding at 20–25 DAS simultaneously with thinning.",
            cultivationHi = "• खेत तैयारी: 2–3 हैरो व पाटा चलाकर भुरभुरी व नमी युक्त क्यारी तैयार करें।\n" +
                "• दूरी व गहराई: कतार 30–45 सेमी × पौधा 10–15 सेमी; गहराई 2–3 सेमी।\n" +
                "• खरपतवार: 20–25 दिन पर विरलीकरण के साथ 1 निराई-गुड़ाई करें।",
            fertilizerEn = "• ICAR Recommended Dose (Irrigated): 32–40 kg N, 16 kg P2O5, 16 kg K2O + 16 kg Sulphur per acre (80–100:40:40:40 kg/ha).\n" +
                "• Oil Booster: Sulphur (via SSP or Gypsum 80–100 kg/acre) is critical to maximize oil %.\n" +
                "• Split: Full P, K, S + 50% N basal; remaining 50% N after 1st irrigation (30–35 DAS).",
            fertilizerHi = "• ICAR अनुशंसित मात्रा: 32–40 किग्रा N, 16 किग्रा P, 16 किग्रा K व 16 किग्रा सल्फर प्रति एकड़ (80–100:40:40:40 किग्रा/हे.)।\n" +
                "• तेल बढ़ाने का उपाय: एसएसपी या जिप्सम से सल्फर अवश्य दें — इससे तेल की मात्रा बढ़ती है।\n" +
                "• विभाजन: पूरा P, K, S व आधी N बुवाई पर; शेष N पहली सिंचाई (30–35 दिन) के बाद।",
            irrigationEn = "• Total Irrigations: 2 light irrigations are usually sufficient.\n" +
                "• Critical Stages: 1) Pre-flowering / branching (30–35 DAS), 2) Siliqua (pod) formation (60–65 DAS).\n" +
                "• Frost Protection: Light irrigation during frost alert protects flowering crop.",
            irrigationHi = "• कुल सिंचाई: 2 हल्की सिंचाई पर्याप्त होती हैं।\n" +
                "• मुख्य अवस्थाएं: 1) फूल आने से पहले (30–35 दिन), 2) फली बनते समय (60–65 दिन)।\n" +
                "• पाला सुरक्षा: पाले की चेतावनी पर हल्की सिंचाई करने से फसल सुरक्षित रहती है।",
            pestDiseaseEn = "• Key Pests: Mustard Aphid (Chepa / Mahu), Painted Bug, Sawfly.\n" +
                "• Key Diseases: White Rust, Alternaria Blight, Sclerotinia Stem Rot.\n" +
                "• Certified IPM (ICAR-DRMR): Sow timely in October (best aphid escape), install 10–12 yellow sticky traps/acre, protect honeybees by spraying only in late evening if ETL (>25 aphids/10 cm twig) is reached.",
            pestDiseaseHi = "• प्रमुख कीट: माहू (चेपा), चितकबरा कीट, आरा मक्खी।\n" +
                "• प्रमुख रोग: सफेद रतुआ, अल्टरनेरिया झुलसा, तना सड़न।\n" +
                "• प्रमाणित IPM: अक्टूबर में समय पर बुवाई करें, 10–12 पीले चिपचिपे ट्रैप/एकड़ लगाएं; मधुमक्खी सुरक्षा हेतु छिड़काव केवल शाम को करें।",
            harvestingEn = "• Maturity: 115–135 days when 75% siliquae (pods) turn yellow and seeds turn dark brown/black.\n" +
                "• Tip: Harvest early morning when dew is present to avoid pod shattering.",
            harvestingHi = "• पकने की अवधि: 115–135 दिन जब 75% फलियां पीली पड़ जाएं।\n" +
                "• टिप: फलियां चटकने से बचाने हेतु सुबह ओस के समय कटाई करें।",
            storageEn = "• Safe Moisture: Sun-dry seeds to below 8% moisture (ICAR standard for oilseeds).\n" +
                "• Storage: Pack in clean, dry gunny bags or airtight drums in a cool dry room.",
            storageHi = "• सुरक्षित नमी: तिलहन मानक के अनुसार बीज को 8% से कम नमी तक सुखाएं।\n" +
                "• भंडारण: सूखी बोरियों या बंद ड्रम में ठंडे व सूखे स्थान पर रखें।",
            estimatedExpenseEn = "• Est. Cost: ₹10,000 – ₹14,000/acre.\n" +
                "• ICAR Expected Yield: 7–10 quintals/acre (18–25 qtl/ha).\n" +
                "• Ref: ICAR-DRMR, Bharatpur.",
            estimatedExpenseHi = "• अनुमानित लागत: ₹10,000 – ₹14,000 प्रति एकड़।\n" +
                "• ICAR अनुमानित उपज: 7–10 क्विंटल/एकड़ (18–25 क्विं/हे.)।\n" +
                "• संदर्भ: ICAR-DRMR, भरतपुर।",
            published = true,
            authorId = "system_seed"
        ),

        // 7. SOYBEAN (ICAR-IISR, Indore)
        CropGuide(
            id = "soybean_oilseed",
            categoryId = "oilseeds",
            cropNameEn = "Soybean",
            cropNameHi = "सोयाबीन",
            introductionEn = "• Botanical Name: Glycine max (Kharif Oilseed & Protein Legume)\n" +
                "• Crop Duration: 90–105 days | Protein: ~40% | Oil: ~20%\n" +
                "• Major States: MP, Maharashtra, Rajasthan, Karnataka, Telangana, Gujarat\n" +
                "• Certified Varieties: JS-95-60, JS-20-29, JS-20-34, JS-20-98, NRC-138, NRC-142, MACS-1407, KDS-726 (Phule Sangam)\n" +
                "• Certified Source: ICAR-IISR, Indore",
            introductionHi = "• वानस्पतिक नाम: Glycine max (प्रमुख खरीफ तिलहन व प्रोटीन फसल)\n" +
                "• फसल अवधि: 90–105 दिन | प्रोटीन: ~40% | तेल: ~20%\n" +
                "• प्रमुख राज्य: मध्य प्रदेश, महाराष्ट्र, राजस्थान, कर्नाटक, तेलंगाना, गुजरात\n" +
                "• प्रमाणित किस्में: JS-95-60, JS-20-29, JS-20-34, JS-20-98, NRC-138, NRC-142, फुले संगम (KDS-726)\n" +
                "• प्रमाणित स्रोत: ICAR-IISR, इंदौर",
            climateEn = "• Ideal Temperature: 26–30°C for germination and active growth; warm sunny weather for pod filling.\n" +
                "• Rainfall: 600–850 mm well-distributed monsoon rain; dry spell at pod-filling cuts seed size.",
            climateHi = "• आदर्श तापमान: अंकुरण व बढ़वार हेतु 26–30°C और फली भरते समय साफ मौसम।\n" +
                "• वर्षा: 600–850 मिमी संतुलित मानसून बारिश।",
            soilEn = "• Best Soil: Well-drained medium to deep black cotton soil or fertile loamy soil.\n" +
                "• Ideal Soil pH: 6.0 – 7.5.\n" +
                "• Waterlogging Risk: Adopt Broad Bed Furrow (BBF) planting for both moisture conservation and drainage.",
            soilHi = "• उपयुक्त मिट्टी: अच्छे जल निकास वाली मध्यम से गहरी काली या दोमट मिट्टी।\n" +
                "• आदर्श pH मान: 6.0 – 7.5।\n" +
                "• सलाह: भारी बारिश व सूखे दोनों से बचाव हेतु BBF (चौड़ी मेड़ व नाली) विधि अपनाएं।",
            sowingSeasonEn = "• Kharif Timely: 15 June – 5 July (after 75–100 mm monsoon rain)\n" +
                "• Late Limit: Up to 15 July (avoid later sowing)",
            sowingSeasonHi = "• खरीफ समय पर: 15 जून से 5 जुलाई (75–100 मिमी बारिश के बाद)\n" +
                "• अंतिम सीमा: 15 जुलाई तक",
            seedRequirementEn = "• Seed Rate: 30–34 kg/acre (75–85 kg/ha) depending on seed size (verify >=70% germination before sowing).\n" +
                "• Certified Seed Treatment (FIR): Carboxin+Thiram 2 g/kg (or Trichoderma 8 g/kg) -> Thiamethoxam (if stem fly endemic) -> Bradyrhizobium japonicum + PSB culture.",
            seedRequirementHi = "• बीज दर: 30–34 किग्रा/एकड़ (75–85 किग्रा/हे.) — बुवाई से पहले अंकुरण क्षमता (>=70%) जांच लें।\n" +
                "• प्रमाणित FIR बीजोपचार: कार्बोक्सिन+थायरम (2 ग्राम/किग्रा) या ट्राइकोडर्मा, फिर ब्रैडीराइजोबियम व पीएसबी से उपचार करें।",
            cultivationEn = "• Land Prep: 1 deep summer ploughing (every 3 yrs) + 2 harrowings; sow using BBF planter or seed drill.\n" +
                "• Spacing & Depth: Row-to-row 45 cm × Plant 5–7 cm (30 cm rows for early varieties); depth 3–4 cm (never >5 cm).\n" +
                "• Weed Control: Critical weed-free period is 15–45 DAS; do 2 inter-cultivations (Dora/Kulpa) at 20 & 35 DAS.",
            cultivationHi = "• खेत तैयारी: 2 हैरो के बाद BBF प्लांटर या सीड ड्रिल से बुवाई करें।\n" +
                "• दूरी व गहराई: 45 × 5–7 सेमी (अगेती किस्म में 30 सेमी कतार); गहराई 3–4 सेमी (5 सेमी से अधिक न हो)।\n" +
                "• खरपतवार: 15–45 दिन सबसे संवेदनशील; 20 व 35 दिन पर डोरा/कुलपा चलाएं।",
            fertilizerEn = "• ICAR Recommended Dose: 8–10 kg N (starter), 24–32 kg P2O5, 8–16 kg K2O + 8 kg Sulphur per acre (20:60–80:20–40:20 kg/ha) full basal.\n" +
                "• Practical Guide/Acre: ~1.25–1.5 bags DAP + 20 kg MOP + 10 kg Bentonite Sulphur (or 3.5 bags SSP + 20 kg Urea + 20 kg MOP).",
            fertilizerHi = "• ICAR अनुशंसित मात्रा: 8–10 किग्रा N, 24–32 किग्रा P, 8–16 किग्रा K व 8 किग्रा सल्फर प्रति एकड़ (20:60–80:20–40 किग्रा/हे.) बुवाई पर।\n" +
                "• व्यावहारिक खाद/एकड़: ~1.5 बोरी डीएपी + 20 किग्रा एमओपी + 10 किग्रा सल्फर (या 3.5 बोरी एसएसपी + 20 किग्रा यूरिया + 20 किग्रा एमओपी)।",
            irrigationEn = "• Rainfed Kharif crop; provide 1–2 protective irrigations if dry spell occurs during:\n" +
                "• Critical Stages: 1) Flowering (35–45 DAS), 2) Pod filling (55–70 DAS).",
            irrigationHi = "• वर्षा आधारित फसल; लंबा सूखा पड़ने पर 1–2 जीवनरक्षक सिंचाई करें:\n" +
                "• मुख्य अवस्थाएं: 1) फूल आते समय (35–45 दिन), 2) फली में दाने भरते समय (55–70 दिन)।",
            pestDiseaseEn = "• Key Pests: Girdle Beetle, Stem Fly, Bihar Hairy Caterpillar, Spodoptera, Whitefly.\n" +
                "• Key Diseases: Yellow Mosaic Virus (YMV), Charcoal Rot, Rhizoctonia Aerial Blight.\n" +
                "• Certified IPM (ICAR-IISR): Grow YMV-tolerant varieties, install 10 yellow sticky traps + 4 pheromone traps + 15 bird perches/acre; remove YMV-infected plants early.",
            pestDiseaseHi = "• प्रमुख कीट: गर्डल बीटल (चक्र भृंग), तना मक्खी, सेमीलूपर, तंबाकू इल्ली, सफेद मक्खी।\n" +
                "• प्रमुख रोग: पीला मोजैक (YMV), चारकोल सड़न, राइजोक्टोनिया झुलसा।\n" +
                "• प्रमाणित IPM: रोग-रोधी किस्में बोएं, 10 पीले ट्रैप + 4 फेरोमोन ट्रैप + 15 खूंटियां/एकड़ लगाएं; पीले मोजैक के रोगी पौधे उखाड़कर नष्ट करें।",
            harvestingEn = "• Maturity: 90–105 days when leaves drop and 90% pods turn yellow-brown.\n" +
                "• Threshing Tip: Adjust thresher RPM to 350–400 to prevent seed coat cracking (critical for seed quality).",
            harvestingHi = "• पकने की अवधि: 90–105 दिन जब पत्तियां झड़ जाएं और 90% फलियां भूरी हो जाएं।\n" +
                "• मड़ाई टिप: दाने टूटने से बचाने हेतु थ्रेशर की गति 350–400 RPM रखें।",
            storageEn = "• Safe Moisture: Dry seeds gently to 10% moisture (avoid harsh midday drying for seed lots).\n" +
                "• Storage: Store in dry ventilated godowns; stack max 5–6 bags high to protect germination.",
            storageHi = "• सुरक्षित नमी: दानों को 10% नमी तक सुखाएं।\n" +
                "• भंडारण: हवादार व सूखे स्थान पर रखें; बीज हेतु 5–6 बोरी से ऊंचा ढेर न लगाएं।",
            estimatedExpenseEn = "• Est. Cost: ₹11,000 – ₹15,500/acre.\n" +
                "• ICAR Expected Yield: 8–12 quintals/acre (20–30 qtl/ha).\n" +
                "• Ref: ICAR-IISR, Indore.",
            estimatedExpenseHi = "• अनुमानित लागत: ₹11,000 – ₹15,500 प्रति एकड़।\n" +
                "• ICAR अनुमानित उपज: 8–12 क्विंटल/एकड़ (20–30 क्विं/हे.)।\n" +
                "• संदर्भ: ICAR-IISR, इंदौर।",
            published = true,
            authorId = "system_seed"
        ),

        // 8. GROUNDNUT (ICAR-DGR / IIGR, Junagadh)
        CropGuide(
            id = "groundnut_oilseed",
            categoryId = "oilseeds",
            cropNameEn = "Groundnut (Moongfali)",
            cropNameHi = "मूंगफली",
            introductionEn = "• Botanical Name: Arachis hypogaea (Kharif & Rabi-Summer Oilseed Legume)\n" +
                "• Crop Duration: 105–125 days | Oil Content: 45–50%\n" +
                "• Major States: Gujarat, Rajasthan, TN, AP, Karnataka, MP, Maharashtra\n" +
                "• Certified Varieties: GJG-22, GJG-32, Girnar-4 & Girnar-5 (High Oleic), TAG-24, Kadiri-6 (K-6), Kadiri Lepakshi (K-1812), TG-37A\n" +
                "• Certified Source: ICAR-DGR, Junagadh",
            introductionHi = "• वानस्पतिक नाम: Arachis hypogaea (खरीफ व रबी-जायद तिलहन)\n" +
                "• फसल अवधि: 105–125 दिन | तेल मात्रा: 45–50%\n" +
                "• प्रमुख राज्य: गुजरात, राजस्थान, तमिलनाडु, आंध्र प्रदेश, कर्नाटक, मध्य प्रदेश, महाराष्ट्र\n" +
                "• प्रमाणित किस्में: GJG-22, GJG-32, गिरनार-4 व 5 (हाई ओलिक), TAG-24, कादरी-6, लेपाक्षी (K-1812), TG-37A\n" +
                "• प्रमाणित स्रोत: ICAR-DGR, जूनागढ़",
            climateEn = "• Ideal Temperature: Warm sunny climate (25–32°C) with 500–750 mm rainfall.\n" +
                "• Caution: Excess rainfall at harvest causes sprouting in bunch varieties and aflatoxin risk.",
            climateHi = "• आदर्श तापमान: गर्म व साफ धूप (25–32°C) तथा 500–750 मिमी वर्षा।\n" +
                "• सावधानी: खुदाई के समय बारिश से गुच्छेदार किस्मों में दाने अंकुरित हो सकते हैं।",
            soilEn = "• Best Soil: Loose, friable, well-drained sandy loam or red sandy soil (allows easy peg penetration into soil).\n" +
                "• Ideal Soil pH: 6.0 – 7.0; rich in Calcium.",
            soilHi = "• उपयुक्त मिट्टी: भुरभुरी, अच्छी जल निकासी वाली बलुई दोमट या लाल बलुई मिट्टी (सूइयां आसानी से जमीन में जाती हैं)।\n" +
                "• आदर्श pH मान: 6.0 – 7.0; कैल्शियम युक्त मिट्टी सर्वोत्तम।",
            sowingSeasonEn = "• Kharif: Mid-June to Mid-July\n" +
                "• Rabi / Summer (Irrigated): Dec – Feb",
            sowingSeasonHi = "• खरीफ: मध्य जून से मध्य जुलाई\n" +
                "• रबी / जायद (सिंचित): दिसंबर से फरवरी",
            seedRequirementEn = "• Bunch Varieties: 40–48 kg bold kernels/acre (100–120 kg/ha).\n" +
                "• Spreading Varieties: 36–40 kg kernels/acre (90–100 kg/ha).\n" +
                "• Certified Seed Treatment: Shell pods just 7–10 days before sowing; treat with Carbendazim 2 g/kg or Trichoderma 5 g/kg + Rhizobium.",
            seedRequirementHi = "• गुच्छेदार किस्में: 40–48 किग्रा दाने/एकड़ (100–120 किग्रा/हे.)।\n" +
                "• फैलने वाली किस्में: 36–40 किग्रा दाने/एकड़ (90–100 किग्रा/हे.)।\n" +
                "• बीजोपचार: बुवाई से 7–10 दिन पहले फली छीलें; कार्बेन्डाजिम 2 ग्राम/किग्रा या ट्राइकोडर्मा + राइजोबियम से उपचार करें।",
            cultivationEn = "• Land Prep: 1 deep ploughing + 2 harrowings to achieve loose friable top 15 cm soil.\n" +
                "• Spacing: Bunch: 30 × 10 cm | Spreading: 30 × 15 cm or 45 × 10 cm; depth 4–5 cm.\n" +
                "• Weed & Pegging Care: Complete all weeding/hoeing before 40–45 DAS; do NOT disturb soil after pegging starts!",
            cultivationHi = "• खेत तैयारी: ऊपरी 15 सेमी मिट्टी को भुरभुरी बनाएं।\n" +
                "• दूरी: गुच्छेदार 30 × 10 सेमी | फैलने वाली 30 × 15 सेमी; गहराई 4–5 सेमी।\n" +
                "• सावधानी: 40–45 दिन से पहले निराई-गुड़ाई पूरी कर लें; सूइयां (पेगिंग) बनने के बाद मिट्टी न हिलाएं।",
            fertilizerEn = "• ICAR Recommended Dose: 8–10 kg N, 16–20 kg P2O5, 16–20 kg K2O per acre (20–25:40–50:40–50 kg/ha) basal.\n" +
                "• Essential Pod-Filling Input: Apply 80–100 kg Gypsum/acre (200–250 kg/ha) near root zone at flowering (30–35 DAS) for Calcium & Sulphur — prevents empty pods (pops).",
            fertilizerHi = "• ICAR अनुशंसित मात्रा: 8–10 किग्रा N, 16–20 किग्रा P, 16–20 किग्रा K प्रति एकड़ (20–25:40–50:40–50 किग्रा/हे.) बुवाई पर।\n" +
                "• जरूरी पोषक तत्व: फूल आते समय (30–35 दिन) जड़ों के पास 80–100 किग्रा जिप्सम/एकड़ डालें — इससे फलियां भरी और मोटी बनती हैं।",
            irrigationEn = "• Critical Stages: Flowering (25–30 DAS), Pegging (40–45 DAS), and Pod filling (60–75 DAS).\n" +
                "• Sprinkler irrigation works best for uniform pegging and pod development.",
            irrigationHi = "• महत्वपूर्ण अवस्थाएं: फूल आना (25–30 दिन), सूई बनना (40–45 दिन) और फली भरना (60–75 दिन)।\n" +
                "• स्प्रिंकलर सिंचाई से फली भराव सर्वोत्तम होता है।",
            pestDiseaseEn = "• Key Pests: White Grub (Safed Lat), Leaf Miner, Thrips (Bud Necrosis vector), Aphids.\n" +
                "• Key Diseases: Tikka Leaf Spot (Early & Late), Collar Rot, Stem Rot.\n" +
                "• Certified IPM: Deep summer ploughing reduces white grub; seed treatment prevents collar rot; spray Neem/KVK-recommended fungicide on early Tikka spots.",
            pestDiseaseHi = "• प्रमुख कीट: सफेद लट (व्हाइट ग्रब), पत्ती सुरंगक, थ्रिप्स और माहू।\n" +
                "• प्रमुख रोग: टिक्का पत्ती धब्बा, कॉलर सड़न, तना सड़न।\n" +
                "• प्रमाणित IPM: गर्मी की गहरी जुताई से सफेद लट घटती है; बीजोपचार से कॉलर सड़न रुकती है; टिक्का के शुरुआती धब्बों पर KVK अनुशंसित छिड़काव करें।",
            harvestingEn = "• Maturity Signs: 75–80% pods show dark inner shell markings and plump pink/red kernels; lower leaves yellow.\n" +
                "• Method: Pull/dig at optimum soil moisture so pods do not remain left in soil.",
            harvestingHi = "• पकने के लक्षण: 75–80% फलियों के अंदर कालापन दिखे और दाने पूरे भर जाएं।\n" +
                "• विधि: हल्की नमी होने पर खुदाई करें ताकि फलियां जमीन में न टूटें।",
            storageEn = "• Safe Moisture: Dry pods promptly to 8% moisture (kernels <7%) to prevent Aspergillus aflatoxin.\n" +
                "• Storage: Store as whole pods in clean dry gunny bags on pallets.",
            storageHi = "• सुरक्षित नमी: एफ्लाटॉक्सिन फफूंद रोकने हेतु फली को 8% नमी तक जल्दी सुखाएं।\n" +
                "• भंडारण: साबुत फलियों को सूखी बोरियों में तख्तों पर हवादार स्थान में रखें।",
            estimatedExpenseEn = "• Est. Cost: ₹16,000 – ₹22,000/acre.\n" +
                "• ICAR Expected Yield: 8–12 quintals pods/acre (Kharif) | 12–16 qtl/acre (Summer).\n" +
                "• Ref: ICAR-DGR, Junagadh.",
            estimatedExpenseHi = "• अनुमानित लागत: ₹16,000 – ₹22,000 प्रति एकड़।\n" +
                "• ICAR अनुमानित उपज: 8–12 क्विंटल फली/एकड़ (खरीफ) | 12–16 क्विंटल/एकड़ (जायद)।\n" +
                "• संदर्भ: ICAR-DGR, जूनागढ़।",
            published = true,
            authorId = "system_seed"
        )
    )

    val allGuides: List<CropGuide> by lazy {
        fieldCropGuides + CertifiedCropCatalogHorticulture.horticultureAndCashGuides
    }

    private val certifiedById: Map<String, CropGuide> by lazy {
        allGuides.associateBy { it.id }
    }

    /**
     * Merges live Firestore guides with the certified pan-India catalog:
     * 1. Custom admin-created or admin-edited guides in Firestore always take priority.
     * 2. Legacy unmodified seed documents in Firestore are seamlessly upgraded to certified guides.
     * 3. Any newly added certified crop guides not yet seeded in Firestore are appended automatically.
     */
    fun mergeWithRemoteGuides(remoteGuides: List<CropGuide>): List<CropGuide> {
        if (remoteGuides.isEmpty()) return allGuides
        val merged = LinkedHashMap<String, CropGuide>()
        for (remote in remoteGuides) {
            val certified = certifiedById[remote.id]
            val isLegacyUnmodified = certified != null && remote.introductionEn.trim() in legacySeedIntros
            merged[remote.id] = if (isLegacyUnmodified) certified!! else remote
        }
        for (certified in allGuides) {
            if (certified.id !in merged) {
                merged[certified.id] = certified
            }
        }
        return merged.values.sortedBy { it.cropNameEn }
    }
}
