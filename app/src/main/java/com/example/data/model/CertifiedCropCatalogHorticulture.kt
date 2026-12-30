package com.example.data.model

/**
 * ICAR-certified Horticulture, Cash Crop, Fruit, and Spice guides for India.
 * Companion to CertifiedCropCatalog (split to maintain clean modular file sizes).
 */
internal object CertifiedCropCatalogHorticulture {

    val horticultureAndCashGuides: List<CropGuide> = listOf(
        // 9. TOMATO (ICAR-IIHR, Bengaluru)
        CropGuide(
            id = "tomato_veg",
            categoryId = "vegetables",
            cropNameEn = "Tomato",
            cropNameHi = "टमाटर",
            introductionEn = "• Botanical Name: Solanum lycopersicum (Year-Round Vegetable)\n" +
                "• Crop Duration: 120–150 days (first harvest 60–70 days after transplanting)\n" +
                "• Major States: MP, AP, Karnataka, Gujarat, Odisha, Maharashtra, WB, Bihar, UP\n" +
                "• Certified Varieties: Arka Rakshak (triple-disease resistant F1), Arka Samrat, Arka Abhed, Arka Vikas, Pusa Rohini, Kashi Vishesh\n" +
                "• Certified Source: ICAR-IIHR, Bengaluru & ICAR-IIVR",
            introductionHi = "• वानस्पतिक नाम: Solanum lycopersicum (साल भर उगने वाली सब्जी)\n" +
                "• फसल अवधि: 120–150 दिन (पहली तुड़ाई रोपाई के 60–70 दिन बाद)\n" +
                "• प्रमुख राज्य: मध्य प्रदेश, आंध्र प्रदेश, कर्नाटक, गुजरात, ओडिशा, महाराष्ट्र, पश्चिम बंगाल, बिहार, यूपी\n" +
                "• प्रमाणित किस्में: अर्का रक्षक (ट्रिपल रोग-रोधी F1), अर्का सम्राट, अर्का अभेद, अर्का विकास, पूसा रोहिणी, काशी विशेष\n" +
                "• प्रमाणित स्रोत: ICAR-IIHR, बेंगलुरु व ICAR-IIVR",
            climateEn = "• Ideal Temperature: Warm sunny days (21–28°C) and cool nights (15–18°C).\n" +
                "• Fruit-Set Limit: Temperatures above 36–38°C or below 10°C cause flower drop and poor red color (lycopene).",
            climateHi = "• आदर्श तापमान: दिन में 21–28°C और रात में 15–18°C सर्वोत्तम।\n" +
                "• सावधानी: 36–38°C से अधिक गर्मी या 10°C से कम ठंड में फूल झड़ते हैं और रंग कम बनता है।",
            soilEn = "• Best Soil: Fertile, well-drained sandy loam to red loamy soil rich in organic matter.\n" +
                "• Ideal Soil pH: 6.0 – 7.0.\n" +
                "• Rotation: Avoid planting after potato, brinjal, or chilli to prevent bacterial wilt.",
            soilHi = "• उपयुक्त मिट्टी: जीवांश युक्त, अच्छे जल निकास वाली बलुई दोमट या लाल दोमट मिट्टी।\n" +
                "• आदर्श pH मान: 6.0 – 7.0।\n" +
                "• फसल चक्र: बैक्टीरियल विल्ट से बचाव हेतु आलू, बैंगन या मिर्च के तुरंत बाद टमाटर न लगाएं।",
            sowingSeasonEn = "• Kharif: May–June (nursery) | June–July (transplanting)\n" +
                "• Rabi: Sept–Oct (nursery) | Oct–Nov (transplanting)\n" +
                "• Summer (Hills/Mild zones): Jan–Feb",
            sowingSeasonHi = "• खरीफ: मई–जून (नर्सरी) | जून–जुलाई (रोपाई)\n" +
                "• रबी: सितंबर–अक्टूबर (नर्सरी) | अक्टूबर–नवंबर (रोपाई)\n" +
                "• जायद / गर्मी: जनवरी–फरवरी",
            seedRequirementEn = "• F1 Hybrids (e.g., Arka Rakshak): 35–45 g/acre (75–100 g/ha) raised in pro-trays with coco-peat.\n" +
                "• Open-Pollinated Varieties: 80–100 g/acre (200–250 g/ha).\n" +
                "• Nursery Care: Cover nursery with 40-mesh insect-proof nylon net to prevent Leaf Curl Virus from day 1.",
            seedRequirementHi = "• F1 हाइब्रिड (अर्का रक्षक आदि): 35–45 ग्राम/एकड़ (75–100 ग्राम/हे.) प्रो-ट्रे में कोकोपीट के साथ।\n" +
                "• देसी किस्में: 80–100 ग्राम/एकड़ (200–250 ग्राम/हे.)।\n" +
                "• नर्सरी सुरक्षा: पत्ती मरोड़ वायरस से बचाव हेतु नर्सरी को 40-मेश कीट-रोधी जाली से ढकें।",
            cultivationEn = "• Bed Prep: Prepare 15–20 cm raised beds (100–120 cm wide) with drip line and 25–30 micron silver-black plastic mulch.\n" +
                "• Spacing: 90–120 × 45 cm (~7,500–9,000 plants/acre); transplant healthy 25-day seedlings in evening.\n" +
                "• Staking: Provide bamboo/GI wire staking at 25–30 DAT for indeterminate hybrids to keep fruits clean and boost yield by 30%.\n" +
                "• Trap Crop: Plant 1 row of Marigold after every 16 rows of tomato to trap fruit borer.",
            cultivationHi = "• बेड तैयारी: 15–20 सेमी उठी क्यारियां (100–120 सेमी चौड़ी) बनाकर ड्रिप और सिल्वर-ब्लैक मल्चिंग लगाएं।\n" +
                "• दूरी: 90–120 × 45 सेमी; 25 दिन की स्वस्थ पौध शाम को रोपें।\n" +
                "• स्टेकिंग: 25–30 दिन पर बांस व तार से सहारा दें — फल साफ रहते हैं और उपज 30% बढ़ती है।\n" +
                "• ट्रैप फसल: फल छेदक नियंत्रण हेतु हर 16 कतार के बाद 1 कतार गेंदा लगाएं।",
            fertilizerEn = "• ICAR-IIHR Dose: 8–10 tonnes well-rotted FYM + 50:30:25 kg NPK/acre (125:75:60 kg/ha) for varieties; hybrids respond to higher drip fertigation.\n" +
                "• Micronutrients: Foliar spray of IIHR Vegetable Special (or Calcium Nitrate + Boron) during flowering & fruit-set prevents Blossom End Rot.",
            fertilizerHi = "• ICAR-IIHR मात्रा: 8–10 टन सड़ी गोबर खाद + 50:30:25 किग्रा N:P:K प्रति एकड़ (125:75:60 किग्रा/हे.); हाइब्रिड में ड्रिप फर्टिगेशन उत्तम।\n" +
                "• सूक्ष्म तत्व: फूल व फल बनते समय कैल्शियम व बोरॉन छिड़काव से फल सड़न (ब्लॉसम एंड रॉट) रुकती है।",
            irrigationEn = "• Drip Irrigation: 2–3 day intervals depending on weather; keeps uniform soil moisture.\n" +
                "• Caution: Sudden heavy watering after dry stress causes fruit cracking; avoid wetting foliage at night.",
            irrigationHi = "• ड्रिप सिंचाई: मौसम अनुसार हर 2–3 दिन में हल्की व समान नमी बनाए रखें।\n" +
                "• सावधानी: लंबे सूखे के बाद अचानक अधिक पानी देने से फल फटने लगते हैं।",
            pestDiseaseEn = "• Key Pests: Whitefly (Tomato Leaf Curl Virus vector), Fruit Borer (Helicoverpa), Leaf Miner (Tuta absoluta).\n" +
                "• Key Diseases: Early Blight, Late Blight, Bacterial Wilt, Leaf Curl Virus.\n" +
                "• Certified IPM (ICAR-IIHR): Use resistant hybrids (Arka Rakshak), install 12–15 yellow sticky traps + 5 pheromone traps/acre, neem oil 3 ml/L, and remove virus-affected plants early.",
            pestDiseaseHi = "• प्रमुख कीट: सफेद मक्खी (पत्ती मरोड़ वायरस वाहक), फल छेदक, टूटा (लीफ माइनर)।\n" +
                "• प्रमुख रोग: अगेती/पछेती झुलसा, बैक्टीरियल विल्ट, लीफ कर्ल वायरस।\n" +
                "• प्रमाणित IPM: रोग-रोधी किस्में (अर्का रक्षक) लगाएं, 12–15 पीले चिपचिपे ट्रैप + 5 फेरोमोन ट्रैप/एकड़ और नीम तेल उपयोग करें।",
            harvestingEn = "• First Picking: 60–70 days after transplanting; continues in 8–12 pickings.\n" +
                "• Harvest Stage: Breaker / Turning pink stage for distant markets; firm red ripe for local markets.",
            harvestingHi = "• पहली तुड़ाई: रोपाई के 60–70 दिन बाद; कुल 8–12 तुड़ाइयां मिलती हैं।\n" +
                "• अवस्था: दूर मंडी हेतु हल्का गुलाबी (ब्रेकर) और स्थानीय बिक्री हेतु पका लाल फल तोड़ें।",
            storageEn = "• Post-Harvest: Pre-cool in shade, grade by size/color, pack in ventilated plastic crates (max 20–22 kg).\n" +
                "• Storage Temp: 12–15°C at 85–90% RH extends shelf life to 10–14 days.",
            storageHi = "• ग्रेडिंग व पैकिंग: छाया में ठंडा कर आकार के अनुसार छांटें और हवादार प्लास्टिक क्रेट में पैक करें।\n" +
                "• भंडारण तापमान: 12–15°C पर 10–14 दिन ताजा रहता है।",
            estimatedExpenseEn = "• Est. Cost: ₹35,000 – ₹55,000/acre (with mulch & staking).\n" +
                "• ICAR Expected Yield: 120–220 quintals/acre (30–55 t/ha for F1 hybrids).\n" +
                "• Ref: ICAR-IIHR, Bengaluru.",
            estimatedExpenseHi = "• अनुमानित लागत: ₹35,000 – ₹55,000 प्रति एकड़ (मल्चिंग व स्टेकिंग सहित)।\n" +
                "• ICAR अनुमानित उपज: 120–220 क्विंटल/एकड़ (30–55 टन/हे.)।\n" +
                "• संदर्भ: ICAR-IIHR, बेंगलुरु।",
            published = true,
            authorId = "system_seed"
        ),

        // 10. POTATO (ICAR-CPRI, Shimla)
        CropGuide(
            id = "potato_veg",
            categoryId = "vegetables",
            cropNameEn = "Potato (Aloo)",
            cropNameHi = "आलू",
            introductionEn = "• Botanical Name: Solanum tuberosum (Major Rabi Vegetable)\n" +
                "• Crop Duration: Early (70–80 days) | Medium (90–100 days) | Late (110–120 days)\n" +
                "• Major States: UP, WB, Bihar, Gujarat, MP, Punjab, Haryana, Assam, HP\n" +
                "• Certified Varieties: Kufri Pukhraj (early), Kufri Bahar, Kufri Jyoti, Kufri Chipsona-1 & 3 (processing), Kufri Mohan, Kufri Khyati, Kufri Neelkanth\n" +
                "• Certified Source: ICAR-CPRI, Shimla",
            introductionHi = "• वानस्पतिक नाम: Solanum tuberosum (प्रमुख रबी सब्जी)\n" +
                "• फसल अवधि: अगेती (70–80 दिन) | मध्यम (90–100 दिन) | देर (110–120 दिन)\n" +
                "• प्रमुख राज्य: यूपी, पश्चिम बंगाल, बिहार, गुजरात, मध्य प्रदेश, पंजाब, हरियाणा, असम, हिमाचल\n" +
                "• प्रमाणित किस्में: कुफरी पुखराज, कुफरी बहार, कुफरी ज्योति, कुफरी चिपसोना-1 व 3, कुफरी मोहन, कुफरी ख्याति\n" +
                "• प्रमाणित स्रोत: ICAR-CPRI, शिमला",
            climateEn = "• Ideal Temperature: Vegetative growth 20–24°C; Tuberization requires cool nights (15–18°C).\n" +
                "• Risk: Temperatures above 30°C stop tuber growth; severe frost (<0°C) burns foliage.",
            climateHi = "• आदर्श तापमान: बढ़वार हेतु 20–24°C; कंद बनने हेतु ठंडी रातें (15–18°C) अनिवार्य हैं।\n" +
                "• जोखिम: 30°C से अधिक तापमान में कंद नहीं बनते और पाले से पत्तियां झुलसती हैं।",
            soilEn = "• Best Soil: Deep, loose, friable, well-drained sandy loam to silt loam soil.\n" +
                "• Ideal Soil pH: 5.5 – 7.0 (slightly acidic suppresses common scab disease).",
            soilHi = "• उपयुक्त मिट्टी: गहरी, भुरभुरी और अच्छे जल निकास वाली बलुई दोमट मिट्टी।\n" +
                "• आदर्श pH मान: 5.5 – 7.0 (हल्की अम्लीय मिट्टी में स्कैब रोग कम होता है)।",
            sowingSeasonEn = "• North Indian Plains (Main Crop): 15 Oct – 10 Nov (Early: 15 Sept – 10 Oct)\n" +
                "• Plateau / Maharashtra / Karnataka (Kharif): June – July\n" +
                "• Hills (Summer): March – April",
            sowingSeasonHi = "• उत्तर भारतीय मैदान (मुख्य फसल): 15 अक्टूबर से 10 नवंबर (अगेती: 15 सितंबर से 10 अक्टूबर)\n" +
                "• पठारी क्षेत्र (खरीफ): जून – जुलाई\n" +
                "• पहाड़ी क्षेत्र: मार्च – अप्रैल",
            seedRequirementEn = "• Certified Seed Tubers: 8–10 quintals/acre (20–25 qtl/ha) of disease-free 30–50 g (35–45 mm) whole tubers.\n" +
                "• Pre-Sprouting: Take seed out of cold store 10–15 days before planting; keep in shade for sturdy 1 cm sprouts.\n" +
                "• Seed Treatment: Dip in Boric Acid 3% (for scab/black scurf) as per CPRI guide.",
            seedRequirementHi = "• प्रमाणित बीज कंद: 8–10 क्विंटल/एकड़ (20–25 क्विं/हे.), 30–50 ग्राम वजन के स्वस्थ साबुत कंद।\n" +
                "• पूर्व-अंकुरण: बुवाई से 10–15 दिन पहले कोल्ड स्टोरेज से निकालकर छाया में हल्का अंकुरित करें।\n" +
                "• बीजोपचार: CPRI अनुशंसा अनुसार बोरिक एसिड 3% से कंद शोधन करें।",
            cultivationEn = "• Land Prep: Deep ploughing + 2–3 harrowings + planking for deep loose tilth.\n" +
                "• Spacing & Planting: Ridge-furrow spacing 60 × 20 cm (plant depth 5–7 cm on ridges).\n" +
                "• Earthing Up (Critical): Earth up ridges at 25–30 days after planting so developing tubers stay covered and do not turn green (solanine).",
            cultivationHi = "• खेत तैयारी: गहरी जुताई व 2–3 हैरो से मिट्टी को भुरभुरा बनाएं।\n" +
                "• दूरी व बुवाई: 60 × 20 सेमी पर मेड़ (रिज) बनाकर 5–7 सेमी गहराई में रोपाई करें।\n" +
                "• मिट्टी चढ़ाना (अनिवार्य): 25–30 दिन बाद मेड़ों पर मिट्टी चढ़ाएं ताकि कंद धूप से हरे न पड़ें।",
            fertilizerEn = "• ICAR-CPRI Dose (Plains): 60–72 kg N, 32 kg P2O5, 40 kg K2O per acre (150–180:80:100 kg/ha) + 8–10 tonnes FYM.\n" +
                "• Split: 50% N + 100% P + 100% K basal in bands below tubers; remaining 50% N at earthing up (25–30 DAP).",
            fertilizerHi = "• ICAR-CPRI मात्रा: 60–72 किग्रा N, 32 किग्रा P, 40 किग्रा K प्रति एकड़ (150–180:80:100 किग्रा/हे.) + 8–10 टन गोबर खाद।\n" +
                "• विभाजन: आधा N व पूरा P, K बुवाई पर; शेष आधा N मिट्टी चढ़ाते समय (25–30 दिन) दें।",
            irrigationEn = "• Method: Light furrow irrigation keeping water below 2/3rd ridge height (never submerge ridges); drip saves 40% water.\n" +
                "• Critical Stages: Stolon formation (20–25 DAP), Tuber initiation (40–45 DAP), Tuber bulking (60–75 DAP).\n" +
                "• Pre-Harvest: Stop irrigation 10–12 days before digging so tuber skin hardens.",
            irrigationHi = "• विधि: नालियों में मेड़ की 2/3 ऊंचाई तक ही हल्का पानी दें (मेड़ न डुबोएं); ड्रिप से 40% पानी बचता है।\n" +
                "• मुख्य अवस्थाएं: 20–25 दिन, 40–45 दिन (कंद बनना) और 60–75 दिन (कंद फूलना)।\n" +
                "• कटाई से पहले: छिलका सख्त होने हेतु खुदाई से 10–12 दिन पहले पानी बंद करें।",
            pestDiseaseEn = "• Key Diseases: Late Blight (Phytophthora infestans — most destructive in foggy cold weather), Early Blight, Black Scurf, Viruses.\n" +
                "• Key Pests: Aphids (virus vector), Cutworm, Whitefly.\n" +
                "• Certified IPM (ICAR-CPRI): Use certified virus-free seed, follow CPRI Late Blight forecast alerts in Dec–Jan, apply prophylactic fungicide spray before cloudy/foggy spells per KVK guidance.",
            pestDiseaseHi = "• प्रमुख रोग: पछेती झुलसा (कोहरे व ठंड में सबसे घातक), अगेती झुलसा, ब्लैक स्कर्फ, वायरस।\n" +
                "• प्रमुख कीट: माहू, कटुआ कीट, सफेद मक्खी।\n" +
                "• प्रमाणित IPM: रोगमुक्त प्रमाणित बीज बोएं, दिसंबर–जनवरी में कोहरे से पहले KVK सलाह से सुरक्षात्मक छिड़काव करें।",
            harvestingEn = "• Dehaulming: Cut/remove green tops (haulms) 10–12 days before digging to harden skin and prevent bruising.\n" +
                "• Digging: Harvest in dry weather when soil is crumbly; avoid sunburn by collecting tubers into shade promptly.",
            harvestingHi = "• बेल कटाई (डीहॉलमिंग): छिलका मजबूत करने हेतु खुदाई से 10–12 दिन पहले हरी पत्तियां काट दें।\n" +
                "• खुदाई: सूखे मौसम में खुदाई कर आलू तुरंत छाया में रखें।",
            storageEn = "• Curing: Cure tubers in cool shade heaps (15–20°C) for 10–14 days so minor cuts heal before bagging.\n" +
                "• Cold Storage: Table/Seed potato: 2–4°C (90–95% RH) | Processing potato (chips): 10–12°C with CIPC to avoid sweetening.",
            storageHi = "• क्योरिंग: बोरी भरने से पहले छाया में 10–14 दिन ढेर लगाकर रखें ताकि छिलका पक्का हो जाए।\n" +
                "• कोल्ड स्टोरेज: खाने/बीज हेतु 2–4°C | चिप्स किस्मों हेतु 10–12°C।",
            estimatedExpenseEn = "• Est. Cost: ₹42,000 – ₹58,000/acre (high seed & cold-store input).\n" +
                "• ICAR Expected Yield: 100–140 quintals/acre (25–35 t/ha).\n" +
                "• Ref: ICAR-CPRI, Shimla.",
            estimatedExpenseHi = "• अनुमानित लागत: ₹42,000 – ₹58,000 प्रति एकड़।\n" +
                "• ICAR अनुमानित उपज: 100–140 क्विंटल/एकड़ (25–35 टन/हे.)।\n" +
                "• संदर्भ: ICAR-CPRI, शिमला।",
            published = true,
            authorId = "system_seed"
        ),

        // 11. ONION (ICAR-DOGR, Pune)
        CropGuide(
            id = "onion_veg",
            categoryId = "vegetables",
            cropNameEn = "Onion (Pyaaz)",
            cropNameHi = "प्याज",
            introductionEn = "• Botanical Name: Allium cepa (3-Season Commercial Crop)\n" +
                "• Crop Duration: 110–130 days after transplanting (plus 40–45 days nursery)\n" +
                "• Major States: Maharashtra, MP, Karnataka, Gujarat, Rajasthan, Bihar, UP, WB\n" +
                "• Certified Varieties: Bhima Super, Bhima Dark Red (Kharif); Bhima Kiran, Bhima Shakti, NHRDF Red (L-28), Agrifound Light Red (Rabi long-storage)\n" +
                "• Certified Source: ICAR-DOGR, Pune & NHRDF",
            introductionHi = "• वानस्पतिक नाम: Allium cepa (तीनों मौसम की प्रमुख फसल)\n" +
                "• फसल अवधि: रोपाई के 110–130 दिन (+ 40–45 दिन नर्सरी)\n" +
                "• प्रमुख राज्य: महाराष्ट्र, मध्य प्रदेश, कर्नाटक, गुजरात, राजस्थान, बिहार, यूपी, पश्चिम बंगाल\n" +
                "• प्रमाणित किस्में: भीमा सुपर, भीमा डार्क रेड (खरीफ); भीमा किरण, भीमा शक्ति, NHRDF रेड, एग्रीफाउंड लाइट रेड (रबी भंडारण हेतु)\n" +
                "• प्रमाणित स्रोत: ICAR-DOGR, पुणे व NHRDF",
            climateEn = "• Vegetative Phase: Mild cool weather (13–21°C) builds healthy leaves.\n" +
                "• Bulb Maturity: Dry warm weather (25–30°C) with long bright days; rain at harvest causes bulb rotting.",
            climateHi = "• बढ़वार: हल्की ठंडक (13–21°C) पत्तियों के विकास के लिए उत्तम।\n" +
                "• कंद पकना: साफ व गर्म शुष्क मौसम (25–30°C); खुदाई के समय बारिश से कंद सड़ते हैं।",
            soilEn = "• Best Soil: Deep, friable, well-drained sandy loam to clay loam soil rich in humus.\n" +
                "• Ideal Soil pH: 6.0 – 7.5.\n" +
                "• Key Advice: Broad Bed Furrow (BBF) is mandatory for Kharif onion to avoid bulb rot.",
            soilHi = "• उपयुक्त मिट्टी: भुरभुरी, अच्छे जल निकास वाली बलुई दोमट या दोमट मिट्टी।\n" +
                "• आदर्श pH मान: 6.0 – 7.5।\n" +
                "• सलाह: खरीफ प्याज में कंद सड़न रोकने हेतु BBF (उठी क्यारी) विधि अपनाएं।",
            sowingSeasonEn = "• Kharif: Nursery May–June | Transplant July–Aug\n" +
                "• Late Kharif (Rangda): Nursery Aug–Sept | Transplant Oct–Nov\n" +
                "• Rabi (Main Storage Crop): Nursery Oct–Nov | Transplant Dec–Jan",
            sowingSeasonHi = "• खरीफ: नर्सरी मई–जून | रोपाई जुलाई–अगस्त\n" +
                "• पछेती खरीफ (रांगड़ा): नर्सरी अगस्त–सितंबर | रोपाई अक्टूबर–नवंबर\n" +
                "• रबी (मुख्य भंडारण फसल): नर्सरी अक्टूबर–नवंबर | रोपाई दिसंबर–जनवरी",
            seedRequirementEn = "• Rabi Seed Rate: 3.2 – 4.0 kg/acre (8–10 kg/ha) for nursery.\n" +
                "• Kharif Seed Rate: 4.0 – 4.8 kg/acre (10–12 kg/ha).\n" +
                "• Seed Treatment: Treat with Thiram/Carbendazim 2 g/kg + Trichoderma viride in nursery soil to stop damping-off.",
            seedRequirementHi = "• रबी बीज दर: 3.2 – 4.0 किग्रा/एकड़ (8–10 किग्रा/हे.)।\n" +
                "• खरीफ बीज दर: 4.0 – 4.8 किग्रा/एकड़ (10–12 किग्रा/हे.)।\n" +
                "• बीजोपचार: नर्सरी में गलन रोकने हेतु थायरम/कार्बेन्डाजिम 2 ग्राम/किग्रा व मिट्टी में ट्राइकोडर्मा मिलाएं।",
            cultivationEn = "• Nursery: Raise seedlings on 15 cm raised beds; transplant 40–45 day old seedlings (pencil thickness) after trimming top 1/3 leaf tip.\n" +
                "• Spacing: 15 × 10 cm on Broad Bed Furrow (120 cm wide beds) for uniform bulb size and easy drip/sprinkler use.\n" +
                "• Weed Control: Shallow roots suffer heavily from weeds; keep weed-free for first 60 days via 2–3 hand weedings.",
            cultivationHi = "• नर्सरी: 15 सेमी उठी क्यारी पर 40–45 दिन की पौध तैयार करें; रोपाई से पहले ऊपरी 1/3 पत्ती काट दें।\n" +
                "• दूरी: 120 सेमी चौड़ी उठी क्यारी (BBF) पर 15 × 10 सेमी दूरी पर रोपें।\n" +
                "• खरपतवार: प्याज की जड़ें उथली होती हैं, इसलिए पहले 60 दिन 2–3 निराई से खेत साफ रखें।",
            fertilizerEn = "• ICAR-DOGR Dose (Rabi): 40 kg N, 20 kg P2O5, 20 kg K2O + 12–16 kg Sulphur per acre (100:50:50:30–40 kg/ha) + 6–8 t FYM.\n" +
                "• Kharif Dose: 30:16:16:8 kg N:P:K:S per acre + Azospirillum & PSB.\n" +
                "• Split: 1/3 N + full P, K, S basal; remaining N in 2 splits at 30 & 45 DAT (stop N after 50 DAT to avoid thick necks & poor storage).",
            fertilizerHi = "• ICAR-DOGR मात्रा (रबी): 40 किग्रा N, 20 किग्रा P, 20 किग्रा K व 12–16 किग्रा सल्फर प्रति एकड़ (100:50:50 किग्रा/हे.) + 6–8 टन गोबर खाद।\n" +
                "• विभाजन: 1/3 N व पूरा P, K, S रोपाई पर; शेष N 30 व 45 दिन पर दें (50 दिन बाद यूरिया बंद करें वरना कंद खराब होते हैं)।",
            irrigationEn = "• Shallow-rooted crop needing frequent light irrigation (every 7–10 days in Rabi; drip/micro-sprinkler increases marketable yield by 15–20%).\n" +
                "• Critical Stop: Stop irrigation 12–15 days before harvest for tight skin and long storage life.",
            irrigationHi = "• रबी में हर 7–10 दिन में हल्की सिंचाई (ड्रिप या मिनी-स्प्रिंकलर से उपज 15–20% बढ़ती है)।\n" +
                "• कटाई से पहले: अच्छे भंडारण हेतु खुदाई से 12–15 दिन पहले पानी बंद कर दें।",
            pestDiseaseEn = "• Key Pest: Onion Thrips (major yield-reducer and IYSV virus vector).\n" +
                "• Key Diseases: Purple Blotch, Stemphylium Blight, Basal Rot.\n" +
                "• Certified IPM (ICAR-DOGR): Plant 2 border rows of Maize as barrier crop around onion field (blocks 70% thrips entry!), use blue sticky traps, and follow KVK spray schedule.",
            pestDiseaseHi = "• प्रमुख कीट: थ्रिप्स (सबसे अधिक नुकसानदेह)।\n" +
                "• प्रमुख रोग: बैंगनी धब्बा (पर्पल ब्लॉच), स्टेम्फीलियम झुलसा, कंद सड़न।\n" +
                "• प्रमाणित IPM: खेत के चारों ओर मक्का की 2 कतारें (बैरियर फसल) लगाने से थ्रिप्स का हमला 70% कम होता है; नीले चिपचिपे ट्रैप लगाएं।",
            harvestingEn = "• Maturity Sign (Rabi): Harvest when 50–75% plant tops fall over naturally (neck-fall).\n" +
                "• Field Curing: Windrow bulbs in field for 3–5 days (covering bulbs with leaves of next row to prevent sunscald), then cut tops leaving 2–2.5 cm neck.",
            harvestingHi = "• पकने के लक्षण (रबी): जब 50–75% पौधों की गर्दन (टॉप) झुक जाए तब खुदाई करें।\n" +
                "• क्योरिंग: खेत में 3–5 दिन पत्तियों से कंद ढककर सुखाएं, फिर 2–2.5 सेमी गर्दन छोड़कर पत्तियां काटें।",
            storageEn = "• Shade Curing: Cure in ventilated shade for 10–14 days before grading.\n" +
                "• Storage Structure: Store well-cured Rabi bulbs in bottom- and side-ventilated Onion Chawl (Kanda Chawl) at 25–30°C & 65–70% RH for 4–6 months.",
            storageHi = "• छाया क्योरिंग: छंटाई से पहले 10–14 दिन हवादार छाया में सुखाएं।\n" +
                "• भंडारण: रबी प्याज को नीचे व किनारे से हवादार कांदा चॉल में रखने पर 4–6 माह सुरक्षित रहता है।",
            estimatedExpenseEn = "• Est. Cost: ₹30,000 – ₹45,000/acre.\n" +
                "• ICAR Expected Yield: 80–120 quintals/acre (Rabi) | 60–85 qtl/acre (Kharif).\n" +
                "• Ref: ICAR-DOGR, Pune.",
            estimatedExpenseHi = "• अनुमानित लागत: ₹30,000 – ₹45,000 प्रति एकड़।\n" +
                "• ICAR अनुमानित उपज: 80–120 क्विंटल/एकड़ (रबी) | 60–85 क्विंटल/एकड़ (खरीफ)।\n" +
                "• संदर्भ: ICAR-DOGR, पुणे।",
            published = true,
            authorId = "system_seed"
        ),

        // 12. SUGARCANE (ICAR-IISR, Lucknow & ICAR-SBI, Coimbatore)
        CropGuide(
            id = "sugarcane_cash",
            categoryId = "cash_crops",
            cropNameEn = "Sugarcane",
            cropNameHi = "गन्ना",
            introductionEn = "• Botanical Name: Saccharum officinarum (Annual Cash Crop + Ratoon)\n" +
                "• Crop Duration: 10–12 months (Spring/Eksali) | 14–16 months (Autumn/Adsali)\n" +
                "• Major States: UP, Maharashtra, Karnataka, Tamil Nadu, Gujarat, Bihar, Haryana, Punjab\n" +
                "• Certified Varieties: North: Co-0118, CoLk-14201, Co-15023, CoS-13235 (Red Rot tolerant) | Tropical: Co-86032, Co-0265 (Phule-265), CoM-0265\n" +
                "• Certified Source: ICAR-IISR, Lucknow & ICAR-SBI, Coimbatore",
            introductionHi = "• वानस्पतिक नाम: Saccharum officinarum (प्रमुख नकदी फसल + पेड़ी)\n" +
                "• फसल अवधि: 10–12 माह (बसंत/एकसाली) | 14–16 माह (शरद/अडसाली)\n" +
                "• प्रमुख राज्य: यूपी, महाराष्ट्र, कर्नाटक, तमिलनाडु, गुजरात, बिहार, हरियाणा, पंजाब\n" +
                "• प्रमाणित किस्में: उत्तर भारत: Co-0118, CoLk-14201, Co-15023, CoS-13235 (रेड रॉट रोधी) | दक्षिण/पश्चिम: Co-86032, CoM-0265\n" +
                "• प्रमाणित स्रोत: ICAR-IISR, लखनऊ व ICAR-SBI, कोयंबटूर",
            climateEn = "• Growth Phase: Warm humid climate (26–34°C) with abundant sunshine.\n" +
                "• Ripening / Sugar Accumulation: Cool dry nights (12–16°C) and clear days boost sucrose/brix %.",
            climateHi = "• बढ़वार: गर्म व आर्द्र मौसम (26–34°C) और भरपूर धूप।\n" +
                "• शर्करा निर्माण: पकते समय ठंडी शुष्क रातें (12–16°C) चीनी की मात्रा (ब्रिक्स) बढ़ाती हैं।",
            soilEn = "• Best Soil: Deep, fertile, well-drained loamy, alluvial, or medium-heavy black soil.\n" +
                "• Ideal Soil pH: 6.5 – 7.5.\n" +
                "• Organic Matter: Green manuring (Dhaincha/Sanai) before planting sharply lifts cane weight.",
            soilHi = "• उपयुक्त मिट्टी: गहरी, उपजाऊ व जल निकास वाली दोमट या काली मिट्टी।\n" +
                "• आदर्श pH मान: 6.5 – 7.5।\n" +
                "• सलाह: बुवाई से पहले ढैंचा/सनई की हरी खाद से उपज में भारी वृद्धि होती है।",
            sowingSeasonEn = "• Autumn (Sharad): Oct – Nov (highest yield + intercropping)\n" +
                "• Spring (Basant — North India): Feb – March\n" +
                "• Adsali (Maharashtra/Karnataka): July – Aug",
            sowingSeasonHi = "• शरदकालीन: अक्टूबर – नवंबर (सर्वाधिक उपज व सह-फसली हेतु उत्तम)\n" +
                "• बसंतकालीन (उत्तर भारत): फरवरी – मार्च\n" +
                "• अडसाली (महाराष्ट्र/कर्नाटक): जुलाई – अगस्त",
            seedRequirementEn = "• Conventional Method: 14,000–16,000 three-budded setts/acre (~25–30 quintals/acre or 60–75 qtl/ha).\n" +
                "• Single-Bud / Trench Settling Method: Only 5,000–6,000 seedlings/acre (cuts seed cost by 70%).\n" +
                "• Sett Treatment: Moist Hot Air Treatment (MHAT) or dip setts in Carbendazim (0.1%) for 10 min before planting.",
            seedRequirementHi = "• सामान्य विधि: 14,000–16,000 तीन-आंख टुकड़े/एकड़ (~25–30 क्विंटल/एकड़)।\n" +
                "• एकल आंख / ट्रेंच विधि: केवल 5,000–6,000 पौध/एकड़ (बीज खर्च में 70% बचत)।\n" +
                "• बीजोपचार: बुवाई से पहले टुकड़ों को कार्बेन्डाजिम (0.1%) घोल में 10 मिनट डुबोएं।",
            cultivationEn = "• Planting Method: Adopt Trench / Paired-Row planting (90–120 cm spacing) for higher cane girth, better airflow, drip irrigation, and intercropping (Potato, Mustard, Garlic, Moong).\n" +
                "• Earthing Up & Propping: Heavy earthing up at 120 days + tying (propping) in Aug–Sept prevents lodging.\n" +
                "• Trash Mulching: Retain dried cane trash between rows in ratoon crop to save moisture and suppress weeds.",
            cultivationHi = "• बुवाई विधि: ट्रेंच (90–120 सेमी दूरी) या जोड़ी कतार विधि अपनाएं — गन्ना मोटा होता है और सह-फसल (आलू, सरसों, मूंग) ले सकते हैं।\n" +
                "• मिट्टी चढ़ाना व बंधाई: 120 दिन पर मिट्टी चढ़ाएं व अगस्त–सितंबर में बंधाई करें ताकि फसल गिरे नहीं।\n" +
                "• पेड़ी प्रबंधन: कतारों के बीच सूखी पत्ती (मल्चिंग) बिछाने से नमी बचती है और खरपतवार रुकते हैं।",
            fertilizerEn = "• ICAR Recommended Dose:\n" +
                "  - North/Sub-Tropical: 60–80 kg N, 24–32 kg P2O5, 24–32 kg K2O/acre (150–200:60–80:60–80 kg/ha).\n" +
                "  - Tropical (MH/KA/TN): 100–120 kg N, 40 kg P2O5, 48 kg K2O/acre (250–300:100:120 kg/ha).\n" +
                "• Split: Full P & K + 1/3 N basal; remaining N in 2 splits by 90–120 days (avoid late N to protect sugar %).",
            fertilizerHi = "• ICAR अनुशंसित मात्रा:\n" +
                "  - उत्तर भारत: 60–80 किग्रा N, 24–32 किग्रा P, 24–32 किग्रा K प्रति एकड़।\n" +
                "  - दक्षिण/पश्चिम भारत: 100–120 किग्रा N, 40 किग्रा P, 48 किग्रा K प्रति एकड़।\n" +
                "• विभाजन: पूरा P, K व 1/3 N बुवाई पर; शेष N 90–120 दिन के भीतर 2 किस्तों में दें।",
            irrigationEn = "• Critical Stages: Germination (0–45 d), Tillering (45–120 d), and Grand Growth phase (120–240 d).\n" +
                "• Schedule: Every 10–12 days in summer and 20–25 days in winter. Sub-surface drip saves 40–50% water & boosts yield by 20%.\n" +
                "• Pre-Harvest: Withhold water 20–25 days before harvest to increase sucrose.",
            irrigationHi = "• मुख्य अवस्थाएं: अंकुरण (0–45 दिन), कल्ले (45–120 दिन) और बढ़वार (120–240 दिन)।\n" +
                "• अंतराल: गर्मी में 10–12 दिन, सर्दी में 20–25 दिन; ड्रिप से 40–50% पानी बचता है।\n" +
                "• कटाई से पहले: चीनी की मात्रा बढ़ाने हेतु कटाई से 20–25 दिन पहले सिंचाई रोक दें।",
            pestDiseaseEn = "• Most Serious Disease: Red Rot ('cancer of sugarcane' — replace susceptible Co-0238 with certified resistant Co-0118, CoLk-14201, Co-15023), Smut, Pokkah Boeng.\n" +
                "• Key Pests: Early Shoot Borer, Top Borer, Pyrilla, White Grub.\n" +
                "• Certified IPM: Use healthy nursery seed, apply Trichoderma enriched compost, release Trichogramma egg parasitoids, and remove red-rot clumps immediately.",
            pestDiseaseHi = "• सबसे घातक रोग: लाल सड़न (रेड रॉट — Co-0238 के स्थान पर प्रमाणित रोधी किस्में Co-0118, CoLk-14201, Co-15023 लगाएं), कंडुआ, पोक्का बोइंग।\n" +
                "• प्रमुख कीट: कंसुआ (अगेती तना छेदक), चोटी बेधक, पायरिला, सफेद लट।\n" +
                "• प्रमाणित IPM: रोगमुक्त बीज, ट्राइकोडर्मा खाद, ट्राइकोग्रामा कार्ड का उपयोग करें और लाल सड़न के थान तुरंत उखाड़ें।",
            harvestingEn = "• Maturity Signs: Hand refractometer Brix reading reaches 18–20%; canes produce metallic sound when tapped and buds stop swelling.\n" +
                "• Cut flush with ground level using sharp billhook for strong ratoon sprouting.",
            harvestingHi = "• पकने के लक्षण: ब्रिक्स रीडिंग 18–20% हो जाए और गन्ना ठोकने पर धातु जैसी आवाज दे।\n" +
                "• कटाई: अच्छी पेड़ी हेतु गन्ने को जमीन की सतह से सटाकर तेज गंडासे से काटें।",
            storageEn = "• Post-Harvest Rule: Cane is not stored — crush or supply to sugar mill within 24 hours of harvesting to avoid rapid sucrose inversion and weight loss.\n" +
                "• Keep harvested bundles shaded if transport is delayed.",
            storageHi = "• कटाई उपरांत नियम: गन्ने को भंडारित नहीं किया जाता — शर्करा व वजन की हानि रोकने हेतु 24 घंटे के भीतर मिल पहुंचाएं।",
            estimatedExpenseEn = "• Est. Cost: ₹45,000 – ₹62,000/acre (plant crop; ratoon costs 30–35% less).\n" +
                "• ICAR Expected Yield: 350–450 quintals/acre (North) | 450–600 qtl/acre (Tropical).\n" +
                "• Ref: ICAR-IISR, Lucknow & SBI.",
            estimatedExpenseHi = "• अनुमानित लागत: ₹45,000 – ₹62,000 प्रति एकड़ (पेड़ी में 30–35% कम खर्च)।\n" +
                "• ICAR अनुमानित उपज: 350–450 क्विंटल/एकड़ (उत्तर) | 450–600 क्विंटल/एकड़ (दक्षिण/पश्चिम)।\n" +
                "• संदर्भ: ICAR-IISR, लखनऊ व SBI।",
            published = true,
            authorId = "system_seed"
        ),

        // 13. COTTON (ICAR-CICR, Nagpur)
        CropGuide(
            id = "cotton_cash",
            categoryId = "cash_crops",
            cropNameEn = "Cotton (Kapas)",
            cropNameHi = "कपास",
            introductionEn = "• Botanical Name: Gossypium hirsutum / G. arboreum (Major Kharif Fibre Crop)\n" +
                "• Crop Duration: 150–180 days (multiple pickings)\n" +
                "• Major States: Gujarat, Maharashtra, Telangana, Rajasthan, Karnataka, AP, Haryana, Punjab, MP\n" +
                "• Certified Types: GEAC-approved BG-II Bt Hybrids (zone-specific), Non-Bt/HDPS ICAR Varieties (Suraj, Phule Yamuna, CICR Bt/non-Bt straight varieties)\n" +
                "• Certified Source: ICAR-CICR, Nagpur",
            introductionHi = "• वानस्पतिक नाम: Gossypium hirsutum (प्रमुख खरीफ रेशा व नकदी फसल)\n" +
                "• फसल अवधि: 150–180 दिन (कई तुड़ाइयां)\n" +
                "• प्रमुख राज्य: गुजरात, महाराष्ट्र, तेलंगाना, राजस्थान, कर्नाटक, आंध्र प्रदेश, हरियाणा, पंजाब, मध्य प्रदेश\n" +
                "• प्रमाणित किस्में: क्षेत्रीय GEAC अनुमोदित BG-II बीटी हाइब्रिड, ICAR HDPS किस्में (सूरज, फुले यमुना आदि)\n" +
                "• प्रमाणित स्रोत: ICAR-CICR, नागपुर",
            climateEn = "• Ideal Temperature: 21–35°C with minimum 180 frost-free days and bright sunny weather during boll bursting.\n" +
                "• Rainfall: 500–850 mm; continuous rain during flowering/boll opening causes boll rot & shedding.",
            climateHi = "• आदर्श तापमान: 21–35°C, पाला-रहित मौसम और टिंडे खिलते समय तेज साफ धूप।\n" +
                "• वर्षा: 500–850 मिमी; टिंडे फटते समय बारिश से रेशे की गुणवत्ता खराब होती है।",
            soilEn = "• Best Soil: Deep, well-drained black cotton soil (Vertisol) in Central/South India and alluvial sandy loam in North India.\n" +
                "• Ideal Soil pH: 6.5 – 8.0.\n" +
                "• Caution: Avoid waterlogged fields; provide drainage furrows.",
            soilHi = "• उपयुक्त मिट्टी: मध्य/दक्षिण भारत की गहरी काली मिट्टी और उत्तर भारत की जलोढ़ दोमट मिट्टी।\n" +
                "• आदर्श pH मान: 6.5 – 8.0।\n" +
                "• सावधानी: जलभराव से फसल में उकठा व झटका (विल्ट) आता है।",
            sowingSeasonEn = "• North Zone (PB, HR, RJ — Irrigated): Mid-April to 15 May\n" +
                "• Central & South Zone (MH, GJ, TS, AP, KA, MP): June – Mid-July (with monsoon)",
            sowingSeasonHi = "• उत्तर क्षेत्र (पंजाब, हरियाणा, राजस्थान): मध्य अप्रैल से 15 मई\n" +
                "• मध्य व दक्षिण क्षेत्र (गुजरात, महाराष्ट्र, तेलंगाना, मप्र): जून से मध्य जुलाई",
            seedRequirementEn = "• Bt Cotton Hybrids: 2 packets/acre (each packet = 450–475 g seed; Refuge-in-Bag / RIB compliant).\n" +
                "• Non-Bt Straight / HDPS Varieties: 3.5–5 kg/acre (8–12 kg/ha).\n" +
                "• Seed Tip: Always buy sealed certified packets with valid lot number & bill.",
            seedRequirementHi = "• बीटी कपास हाइब्रिड: 2 पैकेट/एकड़ (प्रत्येक पैकेट 450–475 ग्राम, RIB प्रमाणित)।\n" +
                "• देसी / HDPS किस्में: 3.5–5 किग्रा/एकड़ (8–12 किग्रा/हे.)।\n" +
                "• टिप: हमेशा पक्के बिल के साथ प्रमाणित सीलबंद बीज खरीदें।",
            cultivationEn = "• Land Prep: Deep summer ploughing (exposes Pink Bollworm pupae to sun) + 2 harrowings.\n" +
                "• Spacing: Irrigated Hybrids 90–120 × 60 cm | Rainfed Hybrids 90 × 45 cm | ICAR HDPS compact varieties 90 × 15 cm.\n" +
                "• Weed Control: First 50–60 days are critical; do 2–3 inter-cultivations + hand weeding.\n" +
                "• Canopy Tip: Nipping/detopping at 90–100 DAS (if excessive height) improves boll size.",
            cultivationHi = "• खेत तैयारी: गर्मी की गहरी जुताई (गुलाबी सुंडी के प्यूपा नष्ट होते हैं) + 2 हैरो।\n" +
                "• दूरी: सिंचित हाइब्रिड 90–120 × 60 सेमी | असिंचित 90 × 45 सेमी | HDPS किस्में 90 × 15 सेमी।\n" +
                "• खरपतवार: शुरुआती 50–60 दिन में 2–3 बार डोरा/निराई-गुड़ाई करें।",
            fertilizerEn = "• ICAR-CICR Dose:\n" +
                "  - Irrigated Hybrids: 40–48 kg N, 20–24 kg P2O5, 20–24 kg K2O/acre (100–120:50–60:50–60 kg/ha).\n" +
                "  - Rainfed Hybrids: 32:16:16 kg NPK/acre (80:40:40 kg/ha).\n" +
                "• Split: Full P, 50% K & 25% N basal; remaining N & K at square formation (35–40 DAS) and boll development (65–70 DAS).\n" +
                "• Foliar Nutrition: Spray 1% Magnesium Sulphate + 2% DAP/19:19:19 at boll filling to prevent leaf reddening (Lalya).",
            fertilizerHi = "• ICAR-CICR मात्रा:\n" +
                "  - सिंचित हाइब्रिड: 40–48 किग्रा N, 20–24 किग्रा P, 20–24 किग्रा K प्रति एकड़।\n" +
                "  - असिंचित: 32:16:16 किग्रा N:P:K प्रति एकड़।\n" +
                "• पर्ण पोषण: पत्तियां लाल होने (लाल्या) से बचाव हेतु टिंडे बनते समय 1% मैग्नीशियम सल्फेट व 2% डीएपी का छिड़काव करें।",
            irrigationEn = "• Critical Stages: Square formation (40–45 DAS), Flowering (60–75 DAS), and Boll development (85–110 DAS).\n" +
                "• Drip irrigation with fertigation increases seed cotton yield by 25–35% and prevents boll drop.",
            irrigationHi = "• महत्वपूर्ण अवस्थाएं: कलियां बनना (40–45 दिन), फूल आना (60–75 दिन) और टिंडे भरना (85–110 दिन)।\n" +
                "• ड्रिप सिंचाई व फर्टिगेशन से उपज 25–35% तक बढ़ती है।",
            pestDiseaseEn = "• Key Pests: Pink Bollworm (PBW — #1 threat), Whitefly, Jassids, Thrips.\n" +
                "• Key Diseases: Cotton Leaf Curl Virus (North), Bacterial Blight, Root Rot, Para Wilt.\n" +
                "• Certified IPM (ICAR-CICR): Do NOT extend crop beyond Dec (terminate early to break PBW cycle), install 2–5 PBW pheromone traps/acre from 45 DAS, spray Neem 5% early, avoid synthetic pyrethroids early in season.",
            pestDiseaseHi = "• प्रमुख कीट: गुलाबी सुंडी (सबसे बड़ा खतरा), सफेद मक्खी, हरा तेला (जैसिड), थ्रिप्स।\n" +
                "• प्रमुख रोग: पत्ती मरोड़ वायरस, जीवाणु झुलसा, जड़ सड़न, पैरा विल्ट।\n" +
                "• प्रमाणित IPM (CICR): दिसंबर से आगे फसल न बढ़ाएं, 45 दिन पर गुलाबी सुंडी के फेरोमोन ट्रैप लगाएं, शुरुआती अवस्था में नीम अर्क उपयोग करें।",
            harvestingEn = "• Picking: Pick clean, fully burst dry bolls in 3–4 pickings after morning dew dries.\n" +
                "• Quality Tip: Avoid mixing dry leaves, bracts, or stained/insect-damaged cotton to fetch top mandi grade.",
            harvestingHi = "• तुड़ाई: सुबह की ओस सूखने के बाद पूरी तरह खिले साफ टिंडों की 3–4 बार तुड़ाई करें।\n" +
                "• गुणवत्ता टिप: सूखे पत्ते व खराब कपास अलग रखें ताकि मंडी में ऊंचा भाव मिले।",
            storageEn = "• Moisture: Ensure seed cotton moisture is below 8–9% before storage.\n" +
                "• Storage: Store in clean dry cotton cloth/gunny bags (avoid plastic/polypropylene bags whose fibres contaminate lint).",
            storageHi = "• नमी: 8–9% से कम नमी होने पर ही भंडारण करें।\n" +
                "• भंडारण: प्लास्टिक बोरों की जगह साफ सूती या जूट के बोरों में रखें ताकि रेशा खराब न हो।",
            estimatedExpenseEn = "• Est. Cost: ₹20,000 – ₹28,000/acre.\n" +
                "• ICAR Expected Yield: 8–12 quintals/acre (Rainfed) | 12–16 qtl/acre (Irrigated).\n" +
                "• Ref: ICAR-CICR, Nagpur.",
            estimatedExpenseHi = "• अनुमानित लागत: ₹20,000 – ₹28,000 प्रति एकड़।\n" +
                "• ICAR अनुमानित उपज: 8–12 क्विंटल/एकड़ (असिंचित) | 12–16 क्विंटल/एकड़ (सिंचित)।\n" +
                "• संदर्भ: ICAR-CICR, नागपुर।",
            published = true,
            authorId = "system_seed"
        ),

        // 14. MANGO (ICAR-CISH, Lucknow & ICAR-IIHR, Bengaluru)
        CropGuide(
            id = "mango_fruit",
            categoryId = "fruits",
            cropNameEn = "Mango (Aam)",
            cropNameHi = "आम",
            introductionEn = "• Botanical Name: Mangifera indica (Perennial National Fruit of India)\n" +
                "• Commercial Bearing: From 4th–5th year (grafted plants); economic life 40+ years\n" +
                "• Major States: UP, AP, Karnataka, Bihar, Gujarat, Telangana, Maharashtra, TN, WB\n" +
                "• Certified Varieties: Dasheri, Langra, Chausa, Mallika, Amrapali (regular bearer/HDP), Ambika, Arunika (ICAR-CISH), Alphonso, Kesar, Banganapalli, Arka Suprabhath\n" +
                "• Certified Source: ICAR-CISH, Lucknow & ICAR-IIHR",
            introductionHi = "• वानस्पतिक नाम: Mangifera indica (भारत का प्रमुख बहुवर्षीय फल)\n" +
                "• फलन शुरुआत: कलमी पौधों में 4–5वें वर्ष से; आर्थिक आयु 40+ वर्ष\n" +
                "• प्रमुख राज्य: यूपी, आंध्र प्रदेश, कर्नाटक, बिहार, गुजरात, तेलंगाना, महाराष्ट्र, तमिलनाडु, पश्चिम बंगाल\n" +
                "• प्रमाणित किस्में: दशहरी, लंगड़ा, चौसा, मल्लिका, आम्रपाली (सघन बागवानी हेतु), अंबिका, अरुणिका (CISH), अल्फांसो, केसर, बंगनपल्ली\n" +
                "• प्रमाणित स्रोत: ICAR-CISH, लखनऊ व ICAR-IIHR",
            climateEn = "• Ideal Temperature: Tropical to subtropical (24–30°C).\n" +
                "• Flowering Key: Dry rain-free weather during Jan–March (flowering) is essential; rain/fog at bloom causes powdery mildew and poor fruit set.",
            climateHi = "• आदर्श तापमान: उष्ण व उपोष्ण जलवायु (24–30°C)।\n" +
                "• बौर अवस्था: जनवरी–मार्च में फूल (बौर) आते समय साफ व शुष्क मौसम जरूरी है।",
            soilEn = "• Best Soil: Deep (at least 2 m), well-drained alluvial, lateritic, or red loamy soil.\n" +
                "• Ideal Soil pH: 5.5 – 7.5; water table must remain below 2 meters.",
            soilHi = "• उपयुक्त मिट्टी: कम से कम 2 मीटर गहरी, अच्छी जल निकासी वाली दोमट या लाल मिट्टी।\n" +
                "• आदर्श pH मान: 5.5 – 7.5; जल स्तर 2 मीटर से नीचे होना चाहिए।",
            sowingSeasonEn = "• Planting Season: Monsoon (July – August) in rainfed zones; Feb–March or Aug–Sept under assured irrigation.\n" +
                "• Propagation: Always plant certified veneer/softwood grafted saplings (never seedling trees).",
            sowingSeasonHi = "• रोपाई का समय: वर्षा ऋतु (जुलाई – अगस्त) सर्वोत्तम; सिंचित क्षेत्र में फरवरी–मार्च में भी रोपाई।\n" +
                "• पौध चयन: हमेशा प्रमाणित नर्सरी से कलमी (ग्राफ्टेड) पौधे ही लगाएं।",
            seedRequirementEn = "• Traditional Spacing (10 × 10 m): 40 grafted plants/acre (100/ha).\n" +
                "• High Density Planting — HDP (5 × 5 m): 160 plants/acre (400/ha).\n" +
                "• Ultra-HDP for Amrapali (2.5 × 2.5 m): 640 plants/acre (1,600/ha) with annual canopy pruning.",
            seedRequirementHi = "• सामान्य बाग (10 × 10 मी): 40 कलमी पौधे/एकड़ (100/हे.)।\n" +
                "• सघन बागवानी — HDP (5 × 5 मी): 160 पौधे/एकड़ (400/हे.)।\n" +
                "• आम्रपाली अति-सघन (2.5 × 2.5 मी): 640 पौधे/एकड़ (नियमित छंटाई सहित)।",
            cultivationEn = "• Pit Prep: Dig 1 × 1 × 1 m pits in May, solarize 15 days, refill with topsoil + 25–30 kg FYM + 1 kg SSP + 2 kg Neem Cake.\n" +
                "• Canopy Management: Remove graft shoots below union; prune dead/crossing branches after harvest so sunlight reaches inner canopy.\n" +
                "• Intercropping: Grow Pulses, Vegetables, Turmeric, or Ginger during first 4–5 pre-bearing years.",
            cultivationHi = "• गड्ढा तैयारी: मई में 1×1×1 मीटर के गड्ढे खोदकर 15 दिन धूप दिखाएं, फिर ऊपरी मिट्टी, 25–30 किग्रा गोबर खाद, 1 किग्रा SSP व 2 किग्रा नीम खली भरें।\n" +
                "• छंटाई: ग्राफ्ट के नीचे से निकलने वाली शाखाएं हटाएं और कटाई के बाद सूखी/उलझी टहनियां छांटें।\n" +
                "• सह-फसल: शुरुआती 4–5 वर्ष बाग में दलहन, सब्जी या हल्दी की खेती से आय लें।",
            fertilizerEn = "• ICAR-CISH Mature Tree Dose (10+ years): 50 kg FYM + 1,000 g N : 500 g P2O5 : 1,000 g K2O per tree/year (scale 1/10th per year of tree age).\n" +
                "• Method: Apply in 30 cm deep circular trench under canopy drip line in Sept–Oct (post-harvest).\n" +
                "• Micronutrient: Spray 0.5% Zinc Sulphate + 0.2% Borax (or IIHR Mango Special) before flowering & at pea-size fruit.",
            fertilizerHi = "• ICAR-CISH पूर्ण वृक्ष मात्रा (10+ वर्ष): 50 किग्रा गोबर खाद + 1 किग्रा N : 500 ग्राम P : 1 किग्रा K प्रति पेड़ प्रति वर्ष (कम उम्र के पेड़ में आयु अनुसार अनुपात दें)।\n" +
                "• विधि: सितंबर–अक्टूबर में पेड़ के घेरे (ड्रिप लाइन) में थाला बनाकर खाद दें।\n" +
                "• सूक्ष्म तत्व: बौर से पहले व मटर बराबर फल पर जिंक व बोरॉन छिड़काव से फल झड़ना रुकता है।",
            irrigationEn = "• Bearing Trees: Stop irrigation 2–3 months before flowering (Oct–Dec) to trigger flowering.\n" +
                "• Fruit Growth: Irrigate every 10–15 days from pea-size fruit stage until 15 days before harvest to prevent fruit drop and increase fruit size.",
            irrigationHi = "• फलदार पेड़: बौर लाने हेतु फूल से 2–3 माह पहले (अक्टूबर–दिसंबर) सिंचाई बंद रखें।\n" +
                "• फल विकास: मटर बराबर फल बनने पर हर 10–15 दिन सिंचाई करें और कटाई से 15 दिन पहले रोक दें।",
            pestDiseaseEn = "• Key Pests: Mango Hopper (Bhunga), Mealy Bug, Fruit Fly, Stem Borer.\n" +
                "• Key Diseases: Powdery Mildew, Anthracnose, Mango Malformation, Black Tip.\n" +
                "• Certified IPM (ICAR-CISH): Tie 30 cm alkathene grease band on tree trunk in Dec (blocks Mealy Bug!), hang 4–6 Methyl Eugenol traps/acre 45 days before harvest for Fruit Fly; avoid spraying during peak bloom to save pollinators.",
            pestDiseaseHi = "• प्रमुख कीट: भुनगा (हॉपर), मिली बग (गुजिया), फल मक्खी, तना छेदक।\n" +
                "• प्रमुख रोग: चूर्णिल आसिता (पाउडरी मिल्ड्यू), एन्थ्रेक्नोज, गुच्छा रोग (मालफॉर्मेशन)।\n" +
                "• प्रमाणित IPM: दिसंबर में तने पर 30 सेमी पॉलीथीन पट्टी व ग्रीस लगाएं (मिली बग बचाव), कटाई से 45 दिन पहले 4–6 मिथाइल यूजीनॉल ट्रैप/एकड़ लगाएं।",
            harvestingEn = "• Maturity: Tapka stage (1–2 ripe fruits drop naturally), shoulders rise above stalk, and specific gravity >1.0.\n" +
                "• Tool: Use ICAR-CISH Mango Harvester leaving 1–2 cm stalk to prevent sap burn and bruising.",
            harvestingHi = "• पकने के लक्षण: टपका अवस्था (1–2 फल प्राकृतिक रूप से गिरने लगें) और फल के कंधे भर जाएं।\n" +
                "• विधि: चेपा (रस) से दाग बचाने हेतु 1–2 सेमी डंठल सहित मैंगो हार्वेस्टर से तोड़ें।",
            storageEn = "• Post-Harvest: De-sap inverted for 3–4 hours, wash cleanly, shade-dry, and pack in CFB ventilated boxes (never use banned Calcium Carbide for ripening!).\n" +
                "• Ripening & Storage: Ripen safely with approved ethylene chambers; cool storage at 12–13°C keeps fruits fresh 2–3 weeks.",
            storageHi = "• चेपा सफाई: फल उल्टा रखकर 3–4 घंटे चेपा निकालें, धोकर छाया में सुखाएं व हवादार बक्सों में पैक करें।\n" +
                "• सुरक्षा नियम: पकाने हेतु प्रतिबंधित कैल्शियम कार्बाइड का प्रयोग बिल्कुल न करें।",
            estimatedExpenseEn = "• Est. Maintenance: ₹25,000 – ₹42,000/acre/year (mature orchard).\n" +
                "• ICAR Expected Yield: 35–60 quintals/acre (traditional) | 60–90 qtl/acre (HDP).\n" +
                "• Ref: ICAR-CISH, Lucknow & IIHR.",
            estimatedExpenseHi = "• वार्षिक रखरखाव: ₹25,000 – ₹42,000 प्रति एकड़।\n" +
                "• ICAR अनुमानित उपज: 35–60 क्विंटल/एकड़ (सामान्य) | 60–90 क्विंटल/एकड़ (सघन बाग)।\n" +
                "• संदर्भ: ICAR-CISH, लखनऊ व IIHR।",
            published = true,
            authorId = "system_seed"
        ),

        // 15. BANANA (ICAR-NRCB, Tiruchirappalli)
        CropGuide(
            id = "banana_fruit",
            categoryId = "fruits",
            cropNameEn = "Banana (Kela)",
            cropNameHi = "केला",
            introductionEn = "• Botanical Name: Musa spp. (India's #1 Fruit by Production)\n" +
                "• Crop Duration: 11–13 months (Main crop) + 9–10 months (Ratoon)\n" +
                "• Major States: AP, Maharashtra, Gujarat, TN, Karnataka, UP, MP, Bihar, WB, Assam, Kerala\n" +
                "• Certified Varieties: Grand Naine (G-9 Tissue Culture), Robusta, Dwarf Cavendish, Poovan, Rasthali, Nendran, Udhayam (ICAR-NRCB), Kaveri Saba\n" +
                "• Certified Source: ICAR-NRCB, Tiruchirappalli",
            introductionHi = "• वानस्पतिक नाम: Musa spp. (भारत का सर्वाधिक उत्पादित फल)\n" +
                "• फसल अवधि: 11–13 माह (मुख्य फसल) + 9–10 माह (पेड़ी)\n" +
                "• प्रमुख राज्य: आंध्र प्रदेश, महाराष्ट्र, गुजरात, तमिलनाडु, कर्नाटक, यूपी, मप्र, बिहार, पश्चिम बंगाल, असम, केरल\n" +
                "• प्रमाणित किस्में: ग्रैंड नैने (G-9 टिश्यू कल्चर), रोबस्टा, ड्वार्फ कैवेंडिश, पूवन, नेंद्रन, उदयम (NRCB)\n" +
                "• प्रमाणित स्रोत: ICAR-NRCB, तिरुचिरापल्ली",
            climateEn = "• Ideal Temperature: Warm humid tropical climate (20–35°C) with high humidity.\n" +
                "• Risks: Cold (<12°C) slows bunch emergence; hot dry winds (>40°C) scorch leaves; windbreaks protect against cyclonic lodging.",
            climateHi = "• आदर्श तापमान: गर्म व आर्द्र जलवायु (20–35°C)।\n" +
                "• जोखिम: 12°C से कम ठंड में घार रुकती है और तेज आंधी से पौधे गिरते हैं (मेड़ पर वायु-रोधी पेड़ लगाएं)।",
            soilEn = "• Best Soil: Deep (1 m+), fertile, well-drained alluvial or clay-loam soil rich in organic carbon.\n" +
                "• Ideal Soil pH: 6.0 – 7.5.\n" +
                "• Drainage: Banana roots suffocate quickly in standing water — raised beds & drainage channels are essential.",
            soilHi = "• उपयुक्त मिट्टी: गहरी, उपजाऊ और जल निकास वाली दोमट मिट्टी।\n" +
                "• आदर्श pH मान: 6.0 – 7.5।\n" +
                "• जल निकास: जड़ों में पानी बिल्कुल न रुकने दें।",
            sowingSeasonEn = "• Main Planting (MH, GJ, UP, Bihar): June – July (Mrig Bahar) or Sept – Oct (Kande Bahar)\n" +
                "• South India (TN, AP, KA): Feb – April & Aug – Sept (with drip)",
            sowingSeasonHi = "• मुख्य रोपाई (महाराष्ट्र, गुजरात, यूपी, बिहार): जून – जुलाई या सितंबर – अक्टूबर\n" +
                "• दक्षिण भारत: फरवरी – अप्रैल व अगस्त – सितंबर",
            seedRequirementEn = "• Certified Planting Material: 1,000–1,200 Virus-Indexed Tissue Culture plants/acre (2,500–3,000/ha) of Grand Naine (NCS-TCP certified lab).\n" +
                "• Why Tissue Culture: Uniform flowering/harvest, 25–30% higher yield, free from Bunchy Top & Panama Wilt.",
            seedRequirementHi = "• प्रमाणित पौध: 1,000–1,200 वायरस-मुक्त टिश्यू कल्चर पौधे/एकड़ (2,500–3,000/हे., NCS-TCP प्रमाणित लैब से)।\n" +
                "• लाभ: समान समय पर कटाई, 25–30% अधिक उपज और रोगमुक्त शुरुआत।",
            cultivationEn = "• Spacing: 1.8 × 1.8 m (~1,200 plants/acre) or Paired Row (1.5 × 1.5 × 2.1 m) for Grand Naine; plant in 45×45×45 cm pits with 10 kg FYM + 250 g Neem Cake.\n" +
                "• Key Operations:\n" +
                "  - Desuckering: Remove unwanted side suckers every 30–45 days; keep only 1 healthy follower after flowering.\n" +
                "  - Propping: Support heavy bunches with bamboo poles.\n" +
                "  - Bunch Care: Remove male bud (denavelling) after last hand opens & cover bunch with perforated sleeve for spotless export-grade fingers.",
            cultivationHi = "• दूरी: 1.8 × 1.8 मीटर (~1,200 पौधे/एकड़); 45×45×45 सेमी गड्ढे में 10 किग्रा गोबर खाद व 250 ग्राम नीम खली डालें।\n" +
                "• मुख्य कार्य:\n" +
                "  - अतिरिक्त कल्ले हटाना (डीसकरिंग): हर 30–45 दिन में फालतू पुत्तियां हटाएं।\n" +
                "  - सहारा (प्रॉपिंग): घार निकलने पर बांस से टेक लगाएं।\n" +
                "  - घार देखभाल: नर फूल काटें और दाग-रहित फलों हेतु छिद्रित बंच कवर चढ़ाएं।",
            fertilizerEn = "• ICAR-NRCB Commercial Dose (per plant/cycle): 200–250 g N, 40–50 g P2O5, 300–350 g K2O + 10 kg FYM.\n" +
                "• Fertigation Advantage: Weekly drip fertigation with water-soluble fertilizers (19:19:19, 13:0:45, Urea) saves 25% fertilizer and lifts bunch weight to 28–35 kg.\n" +
                "• Micronutrient: Spray ICAR-NRCB Banana Shakti (2%) at 3rd, 5th & 7th month.",
            fertilizerHi = "• ICAR-NRCB मात्रा (प्रति पौधा): 200–250 ग्राम N, 40–50 ग्राम P, 300–350 ग्राम K + 10 किग्रा गोबर खाद।\n" +
                "• ड्रिप फर्टिगेशन: साप्ताहिक फर्टिगेशन से 25% खाद बचती है और घार का वजन 28–35 किग्रा तक मिलता है।\n" +
                "• सूक्ष्म तत्व: 3, 5 व 7वें माह में NRCB बनाना शक्ति (2%) का छिड़काव करें।",
            irrigationEn = "• High water-demand crop: Drip irrigation is strongly recommended (12–20 litres/plant/day depending on stage & season).\n" +
                "• Never allow moisture stress during shooting (flowering) and finger filling.",
            irrigationHi = "• सिंचाई: ड्रिप सिंचाई सर्वोत्तम (मौसम व अवस्था अनुसार 12–20 लीटर/पौधा/दिन)।\n" +
                "• फूल (घार) निकलते और फल भरते समय नमी की कमी बिल्कुल न होने दें।",
            pestDiseaseEn = "• Key Diseases: Sigatoka Leaf Spot (fungal), Panama Wilt (Fusarium TR4 — quarantine-level soil disease), Bunchy Top Virus (BBTV).\n" +
                "• Key Pests: Pseudostem Weevil, Rhizome Weevil, Banana Aphid (BBTV vector), Scarring Beetle.\n" +
                "• Certified IPM (ICAR-NRCB): Use only NCS-TCP certified tissue culture plants, keep field weed-free, apply Trichoderma + Pseudomonas bio-consortium, remove & destroy BBTV plants immediately.",
            pestDiseaseHi = "• प्रमुख रोग: सिगाटोका पत्ती धब्बा, पनामा विल्ट (फ्यूजेरियम), बंची टॉप वायरस (BBTV)।\n" +
                "• प्रमुख कीट: तना घुन, कंद घुन, माहू और स्कारिंग बीटल।\n" +
                "• प्रमाणित IPM: केवल प्रमाणित टिश्यू कल्चर पौधे लगाएं, ट्राइकोडर्मा व स्यूडोमोनास का भूमि उपचार करें और वायरस ग्रस्त पौधे तुरंत हटाएं।",
            harvestingEn = "• Maturity: 100–120 days after bunch emergence when finger angles round off (75–80% maturity for distant markets; 90% for local sale) and floral tips dry.\n" +
                "• Handle bunches carefully on foam cushions to avoid latex staining and skin bruising.",
            harvestingHi = "• पकने के लक्षण: घार निकलने के 100–120 दिन बाद फल के कोने गोल हो जाएं (दूर मंडी हेतु 75–80% परिपक्वता)।\n" +
                "• सावधानी: कटाई के बाद घार को गद्देदार सतह पर रखें ताकि छिलके पर खरोंच न आए।",
            storageEn = "• Post-Harvest: De-hand, wash latex in clean water + alum/safe wash, pack in ventilated CFB cartons.\n" +
                "• Cold Chain: Store green mature fruit at 13–14°C (never below 12°C — causes chilling injury); ripen in ethylene chambers.",
            storageHi = "• पैकिंग: पंजे अलग कर साफ पानी से दूध (लेटेक्स) धोएं और हवादार कार्टन में पैक करें।\n" +
                "• तापमान: हरे केले को 13–14°C पर रखें (12°C से नीचे ठंड से काला पड़ जाता है)।",
            estimatedExpenseEn = "• Est. Cost: ₹75,000 – ₹1,10,000/acre (with tissue culture & drip).\n" +
                "• ICAR Expected Yield: 250–350 quintals/acre (25–35 t/acre; 60–85 t/ha).\n" +
                "• Ref: ICAR-NRCB, Tiruchirappalli.",
            estimatedExpenseHi = "• अनुमानित लागत: ₹75,000 – ₹1,10,000 प्रति एकड़ (टिश्यू कल्चर व ड्रिप सहित)।\n" +
                "• ICAR अनुमानित उपज: 250–350 क्विंटल/एकड़ (25–35 टन/एकड़)।\n" +
                "• संदर्भ: ICAR-NRCB, तिरुचिरापल्ली।",
            published = true,
            authorId = "system_seed"
        ),

        // 16. TURMERIC / HALDI (ICAR-IISR, Kozhikode)
        CropGuide(
            id = "turmeric_spice",
            categoryId = "spices",
            cropNameEn = "Turmeric (Haldi)",
            cropNameHi = "हल्दी",
            introductionEn = "• Botanical Name: Curcuma longa (High-Value Rhizome Spice)\n" +
                "• Crop Duration: 7–9 months | Curcumin Content: 3.5–7.0% (variety dependent)\n" +
                "• Major States: Maharashtra, Telangana, Karnataka, TN, AP, Odisha, MP, Meghalaya, Assam\n" +
                "• Certified Varieties: IISR Pragati (high yield + short duration), IISR Pratibha (high curcumin ~6.2%), IISR Alleppey Supreme, Salem, Erode Local, Rajendra Sonia, Lakadong (Meghalaya ~7% curcumin)\n" +
                "• Certified Source: ICAR-IISR, Kozhikode",
            introductionHi = "• वानस्पतिक नाम: Curcuma longa (उच्च मूल्य वाली मसाला फसल)\n" +
                "• फसल अवधि: 7–9 माह | करक्यूमिन मात्रा: 3.5–7.0%\n" +
                "• प्रमुख राज्य: महाराष्ट्र, तेलंगाना, कर्नाटक, तमिलनाडु, आंध्र प्रदेश, ओडिशा, मप्र, मेघालय, असम\n" +
                "• प्रमाणित किस्में: IISR प्रगति, IISR प्रतिभा (~6.2% करक्यूमिन), सेलम, इरोड, राजेंद्र सोनिया, लाकाडोंग\n" +
                "• प्रमाणित स्रोत: ICAR-IISR, कोझिकोड",
            climateEn = "• Ideal Temperature: Warm humid climate (20–35°C) with 1,500 mm annual rainfall or assured drip/furrow irrigation.\n" +
                "• Tolerance: Performs well even under partial shade (intercrop in mango/coconut orchards).",
            climateHi = "• आदर्श तापमान: गर्म व आर्द्र जलवायु (20–35°C) और पर्याप्त वर्षा या सिंचाई।\n" +
                "• विशेषता: हल्की छाया में भी अच्छी होती है (आम/नारियल बाग में सह-फसल हेतु उत्तम)।",
            soilEn = "• Best Soil: Loose, friable, well-drained loamy, alluvial, or red loamy soil rich in organic humus.\n" +
                "• Ideal Soil pH: 5.5 – 7.0 (strictly avoid waterlogged clay soils).",
            soilHi = "• उपयुक्त मिट्टी: भुरभुरी, जीवांश युक्त व अच्छे जल निकास वाली दोमट या लाल दोमट मिट्टी।\n" +
                "• आदर्श pH मान: 5.5 – 7.0 (जलभराव वाली भारी मिट्टी से बचें)।",
            sowingSeasonEn = "• Main Planting Window: Mid-April to Mid-June (with pre-monsoon showers or irrigation).",
            sowingSeasonHi = "• मुख्य बुवाई समय: मध्य अप्रैल से मध्य जून (मानसून पूर्व बारिश या सिंचाई के साथ)।",
            seedRequirementEn = "• Seed Rhizomes: 900–1,000 kg healthy disease-free mother/finger rhizomes/acre (2,500 kg/ha).\n" +
                "• Certified Seed Treatment: Dip rhizomes in Mancozeb/Carbendazim (0.3%) + Quinalphos (0.075%) for 30 min, shade-dry, and coat with Trichoderma before planting.",
            seedRequirementHi = "• बीज प्रकंद (गांठें): 900–1,000 किग्रा/एकड़ (2,500 किग्रा/हे.) स्वस्थ रोगमुक्त गांठें।\n" +
                "• प्रमाणित बीजोपचार: बुवाई से पहले गांठों को अनुशंसित फफूंदनाशी घोल में 30 मिनट डुबोकर छाया में सुखाएं व ट्राइकोडर्मा लगाएं।",
            cultivationEn = "• Raised Beds: Prepare 15–20 cm high, 1.2 m wide raised beds (or ridges) with drainage channels.\n" +
                "• Spacing & Depth: 45 × 25 cm (or 30 × 20 cm on flat beds) at 5–7 cm depth.\n" +
                "• Heavy Mulching (ICAR-IISR Key): Mulch beds with green leaves or paddy straw immediately after planting and repeat at 45 & 90 DAP to conserve moisture and boost yield by 25%.\n" +
                "• Earthing Up: Earth up at 60 & 120 DAP so growing rhizomes stay covered.",
            cultivationHi = "• क्यारी तैयारी: 15–20 सेमी उठी हुई 1.2 मीटर चौड़ी क्यारियां बनाएं।\n" +
                "• दूरी व गहराई: 45 × 25 सेमी (या 30 × 20 सेमी) और 5–7 सेमी गहराई।\n" +
                "• मल्चिंग (अनिवार्य): बुवाई के तुरंत बाद और 45 व 90 दिन पर सूखे पुआल/हरी पत्तियों से मल्चिंग करें — इससे उपज 25% बढ़ती है।\n" +
                "• मिट्टी चढ़ाना: 60 व 120 दिन पर जड़ों पर मिट्टी चढ़ाएं।",
            fertilizerEn = "• ICAR-IISR Dose: 10–12 tonnes FYM + 25–48 kg N, 20–24 kg P2O5, 40–48 kg K2O per acre (60–120:50–60:100–120 kg/ha) + 200 kg Neem Cake.\n" +
                "• Split: Full P & 1/3 K basal; N & remaining K in 2 splits at 45 & 90 DAP.\n" +
                "• Micronutrient: Spray ICAR-IISR Turmeric Micronutrient mix (5 g/L) at 60 & 90 DAP.",
            fertilizerHi = "• ICAR-IISR मात्रा: 10–12 टन गोबर खाद + 25–48 किग्रा N, 20–24 किग्रा P, 40–48 किग्रा K प्रति एकड़ + 200 किग्रा नीम खली।\n" +
                "• विभाजन: पूरा P बुवाई पर; N व K को 45 व 90 दिन पर बांटकर दें।\n" +
                "• सूक्ष्म तत्व: 60 व 90 दिन पर हल्दी सूक्ष्म पोषक तत्व (5 ग्राम/लीटर) का छिड़काव करें।",
            irrigationEn = "• Schedule: Maintain uniform moisture without waterlogging; 15–20 irrigations depending on soil & rainfall.\n" +
                "• Drip irrigation saves 40% water and reduces Rhizome Rot incidence.",
            irrigationHi = "• सिंचाई: बिना जलभराव के समान नमी रखें; वर्षा के अनुसार 15–20 हल्की सिंचाई (ड्रिप सर्वोत्तम)।",
            pestDiseaseEn = "• Key Diseases: Rhizome Rot (Pythium — #1 disease), Leaf Blotch, Leaf Spot.\n" +
                "• Key Pests: Shoot Borer (Conogethes), Rhizome Scale, Thrips.\n" +
                "• Certified IPM (ICAR-IISR): Ensure strict drainage, treat seed rhizomes, apply Trichoderma harzianum enriched FYM + Neem Cake in soil, and drench early rot patches per KVK advice.",
            pestDiseaseHi = "• प्रमुख रोग: प्रकंद सड़न (राइजोम रॉट — सबसे प्रमुख), पत्ती धब्बा (लीफ ब्लॉच)।\n" +
                "• प्रमुख कीट: तना छेदक, कंद स्केल कीट, थ्रिप्स।\n" +
                "• प्रमाणित IPM: जल निकास दुरुस्त रखें, बीजोपचार करें और मिट्टी में ट्राइकोडर्मा युक्त गोबर खाद व नीम खली मिलाएं।",
            harvestingEn = "• Maturity: 7–9 months (Jan–March) when leaves turn yellow and dry down completely.\n" +
                "• Harvest gently without cutting rhizomes; separate mother rhizomes (for seed/sale) and finger rhizomes.",
            harvestingHi = "• पकने की अवधि: 7–9 माह (जनवरी–मार्च) जब पत्तियां पूरी पीली होकर सूख जाएं।\n" +
                "• खुदाई: गांठें कटे बिना सावधानी से खुदाई करें और मातृ व उंगली गांठें अलग करें।",
            storageEn = "• Curing (ICAR Method): Steam-boil clean rhizomes in improved TNAU/IISR boiler for 45–60 min until soft, sun-dry cleanly for 10–15 days to 10% moisture, then polish.\n" +
                "• Dry Recovery: ~20–25% of fresh weight. Store in clean dry double gunny bags.",
            storageHi = "• प्रसंस्करण (क्योरिंग): साफ गांठों को भाप/बॉयलर में 45–60 मिनट उबालें, 10–15 दिन धूप में 10% नमी तक सुखाकर पॉलिश करें।\n" +
                "• सूखी हल्दी प्राप्ति: ताजी उपज का ~20–25%। सूखी दोहरी बोरियों में भंडारण करें।",
            estimatedExpenseEn = "• Est. Cost: ₹42,000 – ₹60,000/acre.\n" +
                "• ICAR Expected Yield: 80–110 quintals fresh/acre (18–25 qtl cured dry/acre).\n" +
                "• Ref: ICAR-IISR, Kozhikode.",
            estimatedExpenseHi = "• अनुमानित लागत: ₹42,000 – ₹60,000 प्रति एकड़।\n" +
                "• ICAR अनुमानित उपज: 80–110 क्विंटल कच्ची (18–25 क्विंटल सूखी हल्दी) प्रति एकड़।\n" +
                "• संदर्भ: ICAR-IISR, कोझिकोड।",
            published = true,
            authorId = "system_seed"
        ),

        // 17. CHILLI / MIRCH (ICAR-IIHR & AICRP Spices)
        CropGuide(
            id = "chilli_spice",
            categoryId = "spices",
            cropNameEn = "Chilli (Mirch)",
            cropNameHi = "मिर्च",
            introductionEn = "• Botanical Name: Capsicum annuum (India is World's #1 Producer & Exporter)\n" +
                "• Crop Duration: 150–180 days (Green picking from 65–75 DAT; Red dry from 100+ DAT)\n" +
                "• Major States: AP (Guntur), Telangana (Khammam/Warangal), MP, Karnataka (Byadgi), Odisha, WB, Maharashtra, Gujarat\n" +
                "• Certified Varieties: Arka Meghana (F1), Arka Harita (F1), Arka Khyati (IIHR), Guntur Sannam (G-4), LCA-334, Teja (S-17), Byadgi Dabbi/Kaddi, Pusa Jwala, Kashi Anmol\n" +
                "• Certified Source: ICAR-IIHR, Bengaluru & AICRP Spices",
            introductionHi = "• वानस्पतिक नाम: Capsicum annuum (भारत विश्व का सबसे बड़ा उत्पादक व निर्यातक)\n" +
                "• फसल अवधि: 150–180 दिन (हरी तुड़ाई 65–75 दिन से; लाल मिर्च 100 दिन बाद)\n" +
                "• प्रमुख राज्य: आंध्र प्रदेश (गुंटूर), तेलंगाना, मध्य प्रदेश, कर्नाटक (ब्याडगी), ओडिशा, पश्चिम बंगाल, महाराष्ट्र, गुजरात\n" +
                "• प्रमाणित किस्में: अर्का मेघना, अर्का हरिता, अर्का ख्याति (IIHR), गुंटूर सन्नम (G-4), तेजा, ब्याडगी, पूसा ज्वाला, काशी अनमोल\n" +
                "• प्रमाणित स्रोत: ICAR-IIHR, बेंगलुरु व AICRP मसाले",
            climateEn = "• Ideal Temperature: Warm humid climate (20–30°C) for growth and warm dry weather during red fruit ripening.\n" +
                "• Risks: Extreme heat (>38°C) or water stress causes heavy flower & fruit drop.",
            climateHi = "• आदर्श तापमान: बढ़वार हेतु 20–30°C और लाल मिर्च पकते समय शुष्क मौसम।\n" +
                "• जोखिम: 38°C से अधिक गर्मी या पानी की कमी से फूल व फल झड़ते हैं।",
            soilEn = "• Best Soil: Well-drained fertile loamy, red loamy, or black cotton soil rich in organic matter.\n" +
                "• Ideal Soil pH: 6.0 – 7.0 (avoid waterlogged or saline soils).",
            soilHi = "• उपयुक्त मिट्टी: अच्छी जल निकासी वाली उपजाऊ दोमट, लाल दोमट या काली मिट्टी।\n" +
                "• आदर्श pH मान: 6.0 – 7.0।",
            sowingSeasonEn = "• Kharif (Main): Nursery May–June | Transplant June–July\n" +
                "• Rabi (Irrigated): Nursery Sept–Oct | Transplant Oct–Nov\n" +
                "• Summer: Nursery Jan | Transplant Feb",
            sowingSeasonHi = "• खरीफ (मुख्य): नर्सरी मई–जून | रोपाई जून–जुलाई\n" +
                "• रबी (सिंचित): नर्सरी सितंबर–अक्टूबर | रोपाई अक्टूबर–नवंबर\n" +
                "• जायद: नर्सरी जनवरी | रोपाई फरवरी",
            seedRequirementEn = "• Open-Pollinated Varieties: 400–600 g/acre (1.0–1.5 kg/ha).\n" +
                "• F1 Hybrids: 200–300 g/acre (500–750 g/ha) raised in pro-trays under 40-mesh insect net.\n" +
                "• Seed Treatment: Trichoderma viride 5 g/kg or Carbendazim 2 g/kg against damping-off.",
            seedRequirementHi = "• देसी किस्में: 400–600 ग्राम/एकड़ (1.0–1.5 किग्रा/हे.)।\n" +
                "• F1 हाइब्रिड: 200–300 ग्राम/एकड़ (500–750 ग्राम/हे.) प्रो-ट्रे व 40-मेश नेट में नर्सरी।\n" +
                "• बीजोपचार: गलन रोग रोकने हेतु ट्राइकोडर्मा 5 ग्राम/किग्रा या कार्बेन्डाजिम 2 ग्राम/किग्रा।",
            cultivationEn = "• Bed Prep: Raised beds with drip irrigation and silver-black plastic mulch (repels thrips/aphids & cuts weeds).\n" +
                "• Spacing: 60 × 45 cm (varieties) or 75–90 × 45–60 cm (spreading hybrids); transplant 30–35 day old seedlings.\n" +
                "• Border Crop: Grow 2 rows of Maize/Sorghum around chilli field to block sucking pests & viruses.",
            cultivationHi = "• बेड तैयारी: उठी क्यारियों पर ड्रिप और सिल्वर-ब्लैक मल्चिंग लगाएं (थ्रिप्स व खरपतवार दोनों घटते हैं)।\n" +
                "• दूरी: 60 × 45 सेमी (देसी) या 75–90 × 45–60 सेमी (हाइब्रिड); 30–35 दिन की पौध रोपें।\n" +
                "• बॉर्डर फसल: खेत के चारों ओर मक्का/ज्वार की 2 कतारें वायरस वाहक कीटों को रोकती हैं।",
            fertilizerEn = "• ICAR Recommended Dose: 8–10 tonnes FYM + 40–48 kg N, 20–24 kg P2O5, 20–24 kg K2O per acre (100–120:50–60:50–60 kg/ha); hybrids under fertigation take higher split K.\n" +
                "• Split: Full P, 50% K & 1/3 N basal; remaining N & K in 2–3 splits at 30, 60 & 90 DAT.\n" +
                "• Flower Drop Control: Spray NAA (Planofix) per label or Boron/Calcium foliar at flowering.",
            fertilizerHi = "• ICAR अनुशंसित मात्रा: 8–10 टन गोबर खाद + 40–48 किग्रा N, 20–24 किग्रा P, 20–24 किग्रा K प्रति एकड़ (100–120:50–60:50–60 किग्रा/हे.)।\n" +
                "• विभाजन: पूरा P व 1/3 N रोपाई पर; शेष N व K 30, 60 व 90 दिन पर दें।\n" +
                "• फूल झड़ना रोकें: फूल अवस्था पर बोरॉन व कैल्शियम का संतुलित छिड़काव करें।",
            irrigationEn = "• Method: Light frequent irrigation (every 5–7 days in furrow or every 2 days on drip); avoid waterlogging which causes Phytophthora root rot.\n" +
                "• Critical Stages: Flowering and fruit development.",
            irrigationHi = "• सिंचाई: हल्की व नियमित सिंचाई (ड्रिप से हर 2 दिन); जलभराव से जड़ सड़न होती है।\n" +
                "• मुख्य अवस्थाएं: फूल आना और फल बनना।",
            pestDiseaseEn = "• Key Pests: Chilli Thrips (upward leaf curl), Yellow Mites (downward leaf curl — Murda), Black Thrips (Thrips parvispinus), Fruit Borer.\n" +
                "• Key Diseases: Anthracnose / Dieback / Fruit Rot, Leaf Curl Virus, Powdery Mildew, Bacterial Wilt.\n" +
                "• Certified IPM (ICAR-IIHR): Use blue + yellow sticky traps (15/acre), neem oil 3 ml/L, rotate CIBRC-approved modes of action per KVK advice to prevent resistance & pesticide residue.",
            pestDiseaseHi = "• प्रमुख कीट: थ्रिप्स (ऊपर की ओर पत्ती मुड़ना), पीली मकड़ी/माइट (नीचे की ओर मुड़ना — मुरड़ा), काला थ्रिप्स, फल छेदक।\n" +
                "• प्रमुख रोग: एन्थ्रेक्नोज (फल सड़न/डाइबैक), लीफ कर्ल वायरस, चूर्णिल आसिता।\n" +
                "• प्रमाणित IPM: 15 नीले व पीले चिपचिपे ट्रैप/एकड़, नीम तेल उपयोग करें; रासायनिक छिड़काव केवल KVK की सलाह व सुरक्षित प्रतीक्षा अवधि (PHI) मानकर करें।",
            harvestingEn = "• Green Chilli: Pick tender full-sized green fruits every 7–10 days from 65–75 DAT.\n" +
                "• Dry Red Chilli: Pick fully ripe bright red fruits with stalk cleanly to retain ASTA color value.",
            harvestingHi = "• हरी मिर्च: 65–75 दिन से हर 7–10 दिन में तुड़ाई करें।\n" +
                "• लाल सूखी मिर्च: पूरी तरह पकी चमकदार लाल मिर्च डंठल सहित तोड़ें।",
            storageEn = "• Hygienic Drying: Dry ripe red chillies on clean tarpaulin/solar dryer (never bare soil!) to 8–10% moisture to prevent Aflatoxin contamination.\n" +
                "• Storage: Pack in clean dry gunny bags or cold store (4–8°C) to preserve bright red color.",
            storageHi = "• स्वच्छ सुखाई: एफ्लाटॉक्सिन से बचाव हेतु मिट्टी के बजाय साफ तिरपाल या सोलर ड्रायर पर 8–10% नमी तक सुखाएं।\n" +
                "• भंडारण: सूखी बोरियों में या चमकदार रंग बनाए रखने हेतु 4–8°C कोल्ड स्टोरेज में रखें।",
            estimatedExpenseEn = "• Est. Cost: ₹35,000 – ₹52,000/acre.\n" +
                "• ICAR Expected Yield: 40–60 quintals green/acre OR 8–14 quintals dry red chilli/acre.\n" +
                "• Ref: ICAR-IIHR & AICRP Spices.",
            estimatedExpenseHi = "• अनुमानित लागत: ₹35,000 – ₹52,000 प्रति एकड़।\n" +
                "• ICAR अनुमानित उपज: 40–60 क्विंटल हरी मिर्च या 8–14 क्विंटल सूखी लाल मिर्च प्रति एकड़।\n" +
                "• संदर्भ: ICAR-IIHR व AICRP मसाले।",
            published = true,
            authorId = "system_seed"
        )
    )
}
