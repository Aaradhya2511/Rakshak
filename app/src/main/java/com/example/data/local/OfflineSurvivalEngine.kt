package com.example.data.local

object OfflineSurvivalEngine {

    data class TriageResponse(
        val answer: String,
        val triageTag: String,
        val latencyMs: Int
    )

    fun generateOfflineResponse(userQuery: String): TriageResponse {
        val q = userQuery.lowercase().trim()
        return when {
            q.contains("snake") || q.contains("saanp") || q.contains("bite") || q.contains("venom") -> TriageResponse(
                triageTag = "CRITICAL • VENOM PROTOCOL",
                latencyMs = 2,
                answer = """
                    🚨 SNAKEBITE / SAANP KAATNE PAR TURANT STEPS:
                    1. Shant rahein (Keep Calm): Ghabrane se heartbeat badhti hai aur venom tezi se failta hai.
                    2. Immobilize Limb (Neutral Position): Kate hue haath/pair ko bilkul sthir (still) aur neutral comfortable position mein rakhein; chalne-phirne na dein.
                       ⚠️ Medical Note: Limb ko zabardasti upar ya heart level se neeche rakhne ke bajay sthir rakhein jab tak doctor examine na karein (WHO / MoHFW India guidance).
                    3. Tight cheezein utaarein: Ring, ghadi, kada ya tight kapde sujan (swelling) aane se pehle turant hata dein.
                    4. Clean Gently: Ghaav ko saaf paani se halka dho lein, ragdein nahi.
                    
                    ⛔ KYA BILKUL NA KAREIN (STRICT DO NOTs):
                    • Ghaav par blade/cut NA lagayein.
                    • Mooh se zeher choosne ki koshish NA karein.
                    • Tight arterial tourniquet (rassi) NA bandhein — isse limb amputate karna pad sakta hai.
                    • Barf (ice) ya electric shock NA dein.
                    • Turant 108 / 112 dial karein aur Anti-Snake Venom (ASV) hospital le jayein.
                """.trimIndent()
            )

            q.contains("cpr") || q.contains("heart") || q.contains("breathing") || q.contains("saans") || q.contains("unconscious") || q.contains("behosh") -> TriageResponse(
                triageTag = "CRITICAL • RESUSCITATION",
                latencyMs = 2,
                answer = """
                    ❤️ ADULT HANDS-ONLY CPR (100–120 BPM PROTOCOL):
                    1. Check Response: Kandhe thapthapayein aur zor se puchein "Kya aap theek hain?" Saans check karein (max 10 sec).
                    2. Call 112 / 108: Speaker mode par emergency call lagayein.
                    3. Chest Compressions:
                       • Chhati ke bilkul beech (sternum center) par ek haath ke upar doosra haath interlock karein.
                       • Kohni (elbows) seedhi rakhein aur 5–6 cm (2 inch) gehra dabayein.
                       • Speed: 100 se 120 compressions per minute (लगभग 2 push har second).
                    4. Cycle: Agar trained hain toh 30 compressions : 2 rescue breaths dein, warna lagatar Hands-Only CPR jari rakhein jab tak madad na aaye.
                """.trimIndent()
            )

            q.contains("bleed") || q.contains("khoon") || q.contains("cut") || q.contains("wound") || q.contains("tourniquet") || q.contains("trauma") -> TriageResponse(
                triageTag = "CRITICAL • HEMORRHAGE CONTROL",
                latencyMs = 2,
                answer = """
                    🩸 SEVERE BLEEDING / ZYADA KHOON BEHNE PAR:
                    1. Direct Pressure: Saaf kapde ya gauze pad se ghaav ko dono haathon se zor se दबाकर rakhein (kam se kam 5–10 min bina hataye).
                    2. Kapda Bheeg Jaye Toh: Pehla kapda MAT hatayein — uske upar doosra kapda rakh kar pressure badhayein.
                    3. Elevate: Agar haddi tooti (fracture) nahi hai, toh zakhmi hisse ko upar sahara dein.
                    4. Life-Threatening Arterial Bleed: Agar khoon fawara (spurting) ban kar nikal raha hai aur direct pressure se nahi ruk raha, toh ghaav se 2–3 inch upar चौड़ी पट्टी (tourniquet) lagayein aur exact time note karein.
                """.trimIndent()
            )

            q.contains("water") || q.contains("paani") || q.contains("thirst") || q.contains("dehydrat") || q.contains("boil") || q.contains("purif") -> TriageResponse(
                triageTag = "SURVIVAL • HYDRATION",
                latencyMs = 2,
                answer = """
                    💧 OFFLINE WATER FINDING & PURIFICATION:
                    1. Paani Kahan Dhoondhein:
                       • Valley/Dhalan ke neeche wale hisse mein behta paani (running stream) dhoondhein.
                       • Subah-subah patton par shabnam (morning dew) ko saaf kapde se sokh kar nichodein.
                    2. Saaf Kaise Karein (3-Step Field Method):
                       • Step A (Pre-filter): Kapde, koyla (charcoal), ret (sand) aur kankad se ganda paani chhaan lein.
                       • Step B (Rolling Boil): Sabse safe! Paani ko 1–3 minute tak ubaalein (pahaadon par 3 minute).
                       • Step C (SODIS Solar Method): Agar aag na ho, toh saaf transparent PET bottle mein paani bhar kar 6 ghante tez dhoop mein rakhein.
                """.trimIndent()
            )

            q.contains("burn") || q.contains("jal") || q.contains("fire") || q.contains("aag") -> TriageResponse(
                triageTag = "HIGH • THERMAL TRAUMA / FIRE",
                latencyMs = 2,
                answer = """
                    🔥 BURN FIRST AID & SURVIVAL FIRE PROTOCOL:
                    • AGAR JAL GAYA HAI (THERMAL BURN):
                      1. 20 Minute Cool Running Water: Jale hue hisse par 15–20 minute tak normal behta paani daalein.
                      2. Jewellery/Kapde Hatayein: Sujan aane se pehle ring/ghadi utaarein (chipka hua kapda mat kheenchein).
                      3. ⛔ Toothpaste, makkhan (butter), tel, haldi ya barf (ice) BILKUL NA lagayein!
                    
                    • AGAR JUNGLE MEIN AAG JALANI HAI (FIRE CRAFT):
                      1. Tinder (Sukhi ghaas, rui), Kindling (patli tehniyan) aur Fuel wood alag ikattha karein.
                      2. Hawa se bachane ke liye Teepee ya Lean-To structure banayein.
                """.trimIndent()
            )

            q.contains("earthquake") || q.contains("bhukamp") || q.contains("flood") || q.contains("baadh") || q.contains("landslide") || q.contains("disaster") -> TriageResponse(
                triageTag = "HIGH • DISASTER PROTOCOL",
                latencyMs = 2,
                answer = """
                    ⛰️ EARTHQUAKE (BHUKAMP) & FLOOD SURVIVAL:
                    • BHUKAMP (DROP • COVER • HOLD ON):
                      1. Turant zameen par baith jayein (DROP), mazboot table ke neeche sir chhupayein (COVER), aur table ka paya pakad kar rakhein (HOLD).
                      2. Lift (elevator) ka use NA karein. Khidki, sheeshe aur bahari deewaron se door rahein.
                      3. Agar malbe (debris) mein phans jayein: Maachis/lighter NA jalayein (gas leak ho sakta hai). Mooh par kapda rakhein aur pipe ya deewar par 3-3 baar knock/whistle bajayein.
                    
                    • BAADH (FLOOD):
                      1. 6 inch behta paani insaan ko gira sakta hai aur 1.5 feet paani car baha sakta hai — behte paani mein mat chalein!
                      2. Main power switch OFF karein aur sabse upari chhat par SOS signal kapda lagayein.
                """.trimIndent()
            )

            q.contains("lost") || q.contains("jungle") || q.contains("forest") || q.contains("shelter") || q.contains("compass") || q.contains("direction") || q.contains("rasta") -> TriageResponse(
                triageTag = "ESSENTIAL • S.T.O.P. NAVIGATION",
                latencyMs = 2,
                answer = """
                    🧭 RASTA BHATAKNE PAR S.T.O.P. SURVIVAL RULE:
                    • S — SIT DOWN (Baith Jayein): Panic mein bhaagne se 80% log aur gehre jungle mein kho jaate hain.
                    • T — THINK (Sochein): Aakhri landmark kya tha? Suraj kis disha mein hai? Kitne ghante ki roshni bachi hai?
                    • O — OBSERVE (Dekhein): Rakshak AI ke 'Compass' tab mein Stabilized Compass Azimuth aur saved waypoint bearing check karein.
                    • P — PLAN (Yojana Banayein):
                      1. Rule of 3s: Insaan 3 min bina hawa, 3 ghante bina shelter (extreme cold/heat), 3 din bina paani aur 3 hafte bina khane ke zinda reh sakta hai.
                      2. Andhera hone se 2 ghante pehle sookhe patton aur tehniyon se insulated A-Frame Shelter banayein.
                      3. Har 1 minute mein 3 baar seeti (whistle) ya Rakshak SOS Morse Torch (... --- ...) chalayein.
                """.trimIndent()
            )

            else -> TriageResponse(
                triageTag = "KEYWORD MATCHER • OFFLINE",
                latencyMs = 2,
                answer = """
                    🛡️ RAKSHAK OFFLINE PROTOCOL MATCHER:
                    Aapka sawaal: "$userQuery"
                    (Note: Yeh module abhi offline rule-based keyword matcher par kaam karta hai; conversational on-device LLM Phase 5 mein add hoga.)
                    
                    Internet band hone par primary assessment (DR-ABC) follow karein:
                    • Danger: Aas-paas khatra (bijli, aag, girta malba) check karein.
                    • Response: Zakhmi se baat karke hosh check karein.
                    • Airway & Breathing: Saans normal hai ya nahi dekhein.
                    • Circulation: Khoon beh raha ho toh saaf kapde se direct pressure dein.
                    
                    Supported Offline Topics:
                    • "Snakebite / Saanp" • "CPR / Behosh" • "Severe Bleeding / Khoon"
                    • "Water Purification" • "Earthquake / Flood" • "Lost in Forest / Shelter"
                    • "Thermal Burn / Aag"
                """.trimIndent()
            )
        }
    }

    fun defaultContacts(): List<EmergencyContactEntity> = listOf(
        EmergencyContactEntity(
            name = "National Emergency Response (ERSS)",
            role = "All-in-One Police, Fire & Medical (India)",
            phoneNumber = "112",
            isOfficialHelpline = true,
            priorityOrder = 1
        ),
        EmergencyContactEntity(
            name = "Emergency Ambulance & Trauma",
            role = "24x7 Critical Medical Dispatch",
            phoneNumber = "108",
            isOfficialHelpline = true,
            priorityOrder = 2
        ),
        EmergencyContactEntity(
            name = "NDRF Disaster & Rescue Control",
            role = "Flood, Earthquake & Landslide Search",
            phoneNumber = "9711077372",
            isOfficialHelpline = true,
            priorityOrder = 3
        ),
        EmergencyContactEntity(
            name = "Fire & Rescue Brigade",
            role = "Fire & Structural Collapse",
            phoneNumber = "101",
            isOfficialHelpline = true,
            priorityOrder = 4
        ),
        EmergencyContactEntity(
            name = "Women & Child Safety Helpline",
            role = "Emergency Distress Support",
            phoneNumber = "1091",
            isOfficialHelpline = true,
            priorityOrder = 5
        )
    )

    fun defaultGuides(): List<SurvivalGuideEntity> = listOf(
        SurvivalGuideEntity(
            id = 1,
            title = "Hands-Only CPR & Unconscious Triage",
            hindiSubtitle = "दिल की धड़कन या सांस रुकने पर तुरंत जीवन रक्षक प्रक्रिया",
            category = "Trauma & CPR",
            severity = "CRITICAL",
            summary = "Immediate chest compression protocol at 100–120 BPM to maintain brain blood flow until ambulance arrives.",
            stepsJoined = "Check scene safety and tap shoulders firmly asking 'Are you okay?'||If no breathing or only gasping, call 112/108 on speakerphone immediately.||Place heel of one hand on center of chest (lower half of sternum), interlock fingers.||Push hard and fast: 5–6 cm deep at 100–120 compressions per minute.||Allow full chest recoil after every push; do not pause for more than 10 seconds.",
            doNotWarning = "DO NOT stop compressions unless the person starts breathing normally or trained paramedics take over.",
            isBookmarked = true
        ),
        SurvivalGuideEntity(
            id = 2,
            title = "Snakebite Protocol (Big Four India)",
            hindiSubtitle = "सांप काटने पर सही प्राथमिक उपचार (Cobra, Krait, Viper)",
            category = "Venom & Bites",
            severity = "CRITICAL",
            summary = "WHO / MoHFW India immobilization and rapid transport protocol for neurotoxic and hemotoxic snakebites.",
            stepsJoined = "Keep the victim completely calm and lying down to slow systemic venom absorption.||Immobilize the bitten limb in a neutral, comfortable position with a loose splint (Note: avoid forcing the limb above or below heart level until assessed by a physician).||Remove rings, watches, anklets, and tight clothing immediately before swelling starts.||Mark the leading edge of local swelling on the skin every 15 minutes with timestamp.||Transport immediately to the nearest Government Hospital equipped with polyvalent Anti-Snake Venom (ASV).",
            doNotWarning = "NEVER cut the wound, NEVER suck venom by mouth, and NEVER apply a tight arterial tourniquet or ice.",
            isBookmarked = true
        ),
        SurvivalGuideEntity(
            id = 3,
            title = "Severe Bleeding & Tourniquet Use",
            hindiSubtitle = "गंभीर चोट और तेज़ खून बहने को रोकने का तरीका",
            category = "First Aid",
            severity = "CRITICAL",
            summary = "Direct pressure, wound packing, and high-and-tight tourniquet protocol for arterial hemorrhage.",
            stepsJoined = "Apply firm, continuous direct pressure directly over the wound using clean cloth or gauze.||If blood soaks through, DO NOT remove the first layer—stack another cloth on top and press harder.||Support the injured limb comfortably if no bone fracture is suspected.||For spurting limb bleeding uncontrolled by pressure, tie a wide cloth band (5cm+) 2–3 inches above the wound and twist with a rigid stick (windlass) until bleeding stops.||Write the exact time of tourniquet application on the victim's forehead.",
            doNotWarning = "DO NOT use thin wire, shoelaces, or string as a tourniquet as they cut into tissue and nerves.",
            isBookmarked = false
        ),
        SurvivalGuideEntity(
            id = 4,
            title = "Fracture Splinting & Spinal Caution",
            hindiSubtitle = "हड्डी टूटने और रीढ़ की चोट में सुरक्षित स्थिरीकरण",
            category = "First Aid",
            severity = "HIGH",
            summary = "Field immobilization using sticks, rolled clothes, or cardboard to prevent internal vascular damage.",
            stepsJoined = "Check pulse, sensation, and finger/toe movement below the fracture site first.||Support the limb in the position found—do not attempt to straighten angled bone fractures.||Pad two rigid splints (wooden branches, trekking poles, folded newspaper) with cloth.||Tie splints securely above and below the fracture joint using triangular bandages or cloth strips.||Recheck circulation (finger color and warmth) every 15 minutes.",
            doNotWarning = "NEVER move a person with suspected neck or back injury unless they are in immediate danger of fire or flood.",
            isBookmarked = false
        ),
        SurvivalGuideEntity(
            id = 5,
            title = "Earthquake & Trapped in Debris Protocol",
            hindiSubtitle = "भूकंप और मलबे में फंसने पर बचाव के नियम",
            category = "Disaster",
            severity = "HIGH",
            summary = "Drop-Cover-Hold defense and acoustic signaling technique for urban search-and-rescue teams.",
            stepsJoined = "During shaking: DROP to hands and knees, take COVER under sturdy furniture, HOLD ON until shaking stops.||Stay away from windows, glass facades, balconies, and elevators.||If trapped under rubble: cover mouth and nose with cloth to avoid inhaling silica dust.||Conserve oxygen and battery—do NOT shout continuously.||Tap rhythmically (3 taps, pause, 3 taps) on metal pipes or concrete walls so NDRF acoustic sensors can locate you.",
            doNotWarning = "NEVER light a match or lighter when trapped after an earthquake due to ruptured LPG/gas pipelines.",
            isBookmarked = false
        ),
        SurvivalGuideEntity(
            id = 6,
            title = "Wilderness Water Procurement & Purification",
            hindiSubtitle = "जंगल या आपदा में पीने का सुरक्षित पानी तैयार करना",
            category = "Wilderness",
            severity = "ESSENTIAL",
            summary = "Improvised multi-stage bio-filtration, boiling, and solar UV disinfection when clean water is unavailable.",
            stepsJoined = "Collect running water from upstream creeks or morning dew soaked with a clean cotton shirt.||Build a 3-layer bottle filter: cloth at neck, crushed charcoal from fire embers, fine sand, and small pebbles.||Boil filtered water at a rolling boil for at least 1 full minute (3 minutes above 2,000m altitude).||If fire is impossible, fill a clear PET bottle and place on a reflective surface in direct sun for 6+ hours (SODIS).",
            doNotWarning = "NEVER drink stagnant pond water untreated or consume seawater/urine during dehydration.",
            isBookmarked = false
        ),
        SurvivalGuideEntity(
            id = 7,
            title = "Hypothermia & Heatstroke Field Management",
            hindiSubtitle = "अत्यधिक ठंड (हाइपोथर्मिया) और लू (हीटस्ट्रोक) से बचाव",
            category = "Wilderness",
            severity = "HIGH",
            summary = "Core temperature stabilization in extreme Himalayan cold or Indian summer heatwaves.",
            stepsJoined = "For Hypothermia: Move out of wind/rain, remove wet clothes immediately, and insulate from the ground with dry leaves/pine needles.||Apply warm water bottles or skin-to-skin warmth to armpits, chest, and groin first—not extremities.||For Heatstroke: Move to shade, strip excess layers, spray skin with cool water, and fan aggressively.||Give small sips of ORS (1 liter water + 6 tsp sugar + 0.5 tsp salt) only if fully conscious.",
            doNotWarning = "DO NOT rub frostbitten hands/feet or immerse a hypothermia victim directly into hot water.",
            isBookmarked = false
        )
    )

    fun defaultWaypoints(): List<OfflineWaypointEntity> = listOf(
        OfflineWaypointEntity(
            title = "Sector Alpha Safe Shelter (Sample Reference)",
            category = "SHELTER",
            latitude = 28.6139,
            longitude = 77.2090,
            elevationMeters = 216,
            notes = "Sample waypoint — tap 'MARK SPOT' to save your actual local shelter coordinates",
            isTarget = true
        ),
        OfflineWaypointEntity(
            title = "District Trauma & ASV Center (Sample Reference)",
            category = "HOSPITAL",
            latitude = 28.6280,
            longitude = 77.2195,
            elevationMeters = 221,
            notes = "Sample hospital waypoint — add your nearest local ASV hospital before travel",
            isTarget = false
        ),
        OfflineWaypointEntity(
            title = "Freshwater Spring Point (Sample Reference)",
            category = "WATER",
            latitude = 28.6045,
            longitude = 77.1980,
            elevationMeters = 208,
            notes = "Sample water waypoint — boil for 1 min before consumption",
            isTarget = false
        ),
        OfflineWaypointEntity(
            title = "Ridge Extraction Clearing (Sample Reference)",
            category = "EXTRACTION",
            latitude = 28.6350,
            longitude = 77.1910,
            elevationMeters = 248,
            notes = "Sample open clearing waypoint for night SOS strobe visibility",
            isTarget = false
        )
    )

    fun defaultPacks(): List<OfflinePackEntity> = listOf(
        OfflinePackEntity(
            packId = "pack_india_trauma_db",
            title = "Bundled First-Aid & Survival Protocol Database",
            category = "BUNDLED_DB",
            description = "Implemented & active in Room SQLite: 7 structured first-aid, trauma, snakebite & disaster guides.",
            sizeMb = 1,
            ramImpactMb = 8,
            isInstalled = true,
            version = "v1.0-sqlite"
        ),
        OfflinePackEntity(
            packId = "pack_morse_siren_audio",
            title = "Bundled SOS Siren & Camera Morse Controller",
            category = "BUNDLED_TOOL",
            description = "Implemented & active: Hardware ToneGenerator alarm, CameraManager SOS torch & 112 dialer.",
            sizeMb = 1,
            ramImpactMb = 6,
            isInstalled = true,
            version = "v1.0-native"
        ),
        OfflinePackEntity(
            packId = "pack_hinglish_voice_triage",
            title = "Bundled Rule-Based Survival Keyword Matcher",
            category = "BUNDLED_TRIAGE",
            description = "Implemented & active: Offline Hinglish/English keyword matcher for immediate emergency steps.",
            sizeMb = 1,
            ramImpactMb = 10,
            isInstalled = true,
            version = "v1.0-rules"
        ),
        OfflinePackEntity(
            packId = "pack_tiny_rag_int4",
            title = "On-Device Quantized Survival LLM + RAG",
            category = "PLANNED_PHASE_5",
            description = "Planned for Phase 5: Local quantized GGUF model & semantic vector retrieval for 4 GB RAM devices.",
            sizeMb = 142,
            ramImpactMb = 210,
            isInstalled = false,
            version = "Planned (Phase 5)"
        ),
        OfflinePackEntity(
            packId = "pack_topo_north_central",
            title = "Offline OpenStreetMap / MapLibre Regional Tiles",
            category = "PLANNED_PHASE_4",
            description = "Planned for Phase 4: Regional offline vector map downloader with pause/resume support.",
            sizeMb = 94,
            ramImpactMb = 45,
            isInstalled = false,
            version = "Planned (Phase 4)"
        ),
        OfflinePackEntity(
            packId = "pack_topo_himalaya_coastal",
            title = "Offline Rescue Routing Engine (GraphHopper)",
            category = "PLANNED_PHASE_4",
            description = "Planned for Phase 4: Offline turn-by-turn trail & road routing to verified safe points.",
            sizeMb = 68,
            ramImpactMb = 38,
            isInstalled = false,
            version = "Planned (Phase 4)"
        )
    )
}
