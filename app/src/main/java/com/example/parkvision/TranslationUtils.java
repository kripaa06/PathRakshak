package com.example.parkvision;

import java.util.HashMap;
import java.util.Map;

public class TranslationUtils {

    private static final Map<String, String> translationMap = new HashMap<>();

    static {
        // Location names
        translationMap.put("MG Road Junction", "ಎಂ ಜಿ ರಸ್ತೆ ಜಂಕ್ಷನ್");
        translationMap.put("Indiranagar 100ft Road", "ಇಂದಿರಾನಗರ 100 ಅಡಿ ರಸ್ತೆ");
        translationMap.put("Koramangala 5th Block", "ಕೋರಮಂಗಲ 5ನೇ ಬ್ಲಾಕ್");
        translationMap.put("Whitefield Main Road", "ವೈಟ್‌ಫೀಲ್ಡ್ ಮುಖ್ಯ ರಸ್ತೆ");
        translationMap.put("Commercial Street", "ಕಮರ್ಷಿಯಲ್ ಸ್ಟ್ರೀಟ್");
        translationMap.put("Brigade Road Crossing", "ಬ್ರಿಗೇಡ್ ರಸ್ತೆ ಕ್ರಾಸಿಂಗ್");
        translationMap.put("KR Market Junction", "ಕೆ ಆರ್ ಮಾರ್ಕೆಟ್ ಜಂಕ್ಷನ್");
        translationMap.put("Majestic Area", "ಮೆಜೆಸ್ಟಿಕ್ ಪ್ರದೇಶ");
        translationMap.put("Shivajinagar", "ಶಿವಾಜಿನಗರ್");
        translationMap.put("BENGALURU CENTRAL", "ಬೆಂಗಳೂರು ಕೇಂದ್ರ");
        translationMap.put("INDIRANAGAR PRECINCT", "ಇಂದಿರಾನಗರ ವಲಯ");
        translationMap.put("KORAMANGALA SECTOR", "ಕೋರಮಂಗಲ ವಲಯ");
        translationMap.put("WHITEFIELD ZONE", "ವೈಟ್‌ಫೀಲ್ಡ್ ವಲಯ");

        // Police Stations and Labels
        translationMap.put("Police Station", "ಪೊಲೀಸ್ ಠಾಣೆ");
        translationMap.put("Phone", "ದೂರವಾಣಿ");
        translationMap.put("History Log", "ಇತಿಹಾಸ");
        translationMap.put("Kodigehalli", "ಕೋಡಿಗೆಹಳ್ಳಿ");
        translationMap.put("HAL Old Airport", "ಎಚ್ಎಎಲ್ ಹಳೇ ವಿಮಾನ ನಿಲ್ದಾಣ");
        translationMap.put("Malleshwaram", "ಮಲ್ಲೇಶ್ವರಂ");
        translationMap.put("Rajajinagar", "ರಾಜಾಜಿನಗರ");
        translationMap.put("Upparpet", "ಉಪ್ಪಾರಪೇಟೆ");
        translationMap.put("Hebbala", "ಹೆಬ್ಬಾಳ");
        translationMap.put("Hulimavu", "ಹುಳಿಮಾವು");
        translationMap.put("Chikkajala", "ಚಿಕ್ಕಜಾಲ");
        translationMap.put("Electronic City", "ಎಲೆಕ್ಟ್ರಾನಿಕ್ ಸಿಟಿ");
        translationMap.put("K.R. Pura", "ಕೆ.ಆರ್. ಪುರ");
        translationMap.put("Halasuru Gate", "ಹಲಸೂರು ಗೇಟ್");
        translationMap.put("HSR Layout", "ಎಚ್‌ಎಸ್‌ಆರ್ ಲೇಔಟ್");
        translationMap.put("City Market", "ಸಿಟಿ ಮಾರ್ಕೆಟ್");
        translationMap.put("Mahadevapura", "ಮಹದೇವಪುರ");
        translationMap.put("Magadi Road", "ಮಾಗಡಿ ರಸ್ತೆ");


        // Vehicle types
        translationMap.put("Heavy Vehicle", "ಭಾರೀ ವಾಹನ");
        translationMap.put("Four Wheeler", "ನಾಲ್ಕು ಚಕ್ರದ ವಾಹನ");
        translationMap.put("Three Wheeler", "مೂರು ಚಕ್ರದ ವಾಹನ"); // wait, lets write ಮೂರು properly in Kannada: ಮೂರು ಚಕ್ರದ ವಾಹನ
        translationMap.put("Three Wheeler", "ಮೂರು ಚಕ್ರದ ವಾಹನ");
        translationMap.put("Two Wheeler", "ದ್ವಿಚಕ್ರ ವಾಹನ");

        // Severity
        translationMap.put("CRITICAL", "ಅತಿ ಗಂಭೀರ");
        translationMap.put("HIGH", "ಹೆಚ್ಚು");
        translationMap.put("MEDIUM", "ಮಧ್ಯಮ");
        translationMap.put("LOW", "ಕಡಿಮೆ");

        // Violations & Descriptions
        translationMap.put("Double-Decker Bus Parked Illegally", "ಡಬಲ್ ಡೆಕ್ಕರ್ ಬಸ್ ಕಾನೂನುಬಾಹಿರವಾಗಿ ಪಾರ್ಕ್ ಮಾಡಲಾಗಿದೆ");
        translationMap.put("SUV Double Parking", "ಎಸ್‌ಯುವಿ ಡಬಲ್ ಪಾರ್ಕಿಂಗ್");
        translationMap.put("Auto-rickshaw Congesting Lane", "ಆಟೋರಿಕ್ಷಾ ಲೇನ್ ದಟ್ಟಣೆ");
        translationMap.put("Delivery Bike on Footpath", "ಫುಟ್‌ಪಾತ್‌ನಲ್ಲಿ ಡೆಲಿವರಿ ಬೈಕ್");
        translationMap.put("Cargo Truck Blocking Loading Bay", "ಸರಕು ಸಾಗಣೆ ಟ್ರಕ್ ಲೋಡಿಂಗ್ ಬೇ ಅನ್ನು ನಿರ್ಬಂಧಿಸುತ್ತಿದೆ");
        translationMap.put("Sedan Parking in No-Parking Zone", "ನೋ-ಪಾರ್ಕಿಂಗ್ ವಲಯದಲ್ಲಿ ಸೆಡಾನ್ ಪಾರ್ಕಿಂಗ್");
        translationMap.put("Illegal parking by large vehicles", "ದೊಡ್ಡ ವಾಹನಗಳಿಂದ ಕಾನೂನುಬಾಹಿರ ಪಾರ್ಕಿಂಗ್");
        translationMap.put("Congestion impact: Very High", "ದಟ್ಟಣೆ ಪರಿಣಾಮ: ತುಂಬಾ ಹೆಚ್ಚು");
        translationMap.put("AI detected severe parking congestion. Large vehicles involved in violation. Immediate response recommended.", 
                "ಎಐ ತೀವ್ರ ಪಾರ್ಕಿಂಗ್ ದಟ್ಟಣೆಯನ್ನು ಪತ್ತೆಹಚ್ಚಿದೆ. ಉಲ್ಲಂಘನೆಯಲ್ಲಿ ದೊಡ್ಡ ವಾಹನಗಳು भागಿಯಾಗಿವೆ. ತಕ್ಷಣದ ಪ್ರತಿಕ್ರಿಯೆಯನ್ನು ಶಿಫಾರಸು ಮಾಡಲಾಗಿದೆ.");

        // Decline reasons
        translationMap.put("Busy with another task", "ಬೇರೆ ಕೆಲಸದಲ್ಲಿ ಕಾರ್ಯನಿರತರಾಗಿದ್ದಾರೆ");
        translationMap.put("Emergency", "ತುರ್ತು ಪರಿಸ್ಥಿತಿ");
        translationMap.put("Vehicle Issue", "ವಾಹನ ಸಮಸ್ಯೆ");
        translationMap.put("Already Assigned", "ಈಗಾಗಲೇ ನಿಯೋಜಿಸಲಾಗಿದೆ");
        translationMap.put("Other (Please specify)", "ಇತರೆ (ದಯವಿಟ್ಟು ನಿರ್ದಿಷ್ಟಪಡಿಸಿ)");
        translationMap.put("Why are you declining this mission?", "ನೀವು ಈ ನಿಯೋಜನೆಯನ್ನು ಏಕೆ ನಿರಾಕರಿಸುತ್ತಿದ್ದೀರಿ?");
        translationMap.put("⚠️ Declining dispatches will audit your account and decrease your reliability score.", 
                "⚠️ ರವಾನೆಗಳನ್ನು ನಿರಾಕರಿಸುವುದರಿಂದ ನಿಮ್ಮ ಖಾತೆಯನ್ನು ಪರಿಶೀಲಿಸಲಾಗುತ್ತದೆ ಮತ್ತು ನಿಮ್ಮ ವಿಶ್ವಾಸಾರ್ಹತೆಯ ಸ್ಕೋರ್ ಅನ್ನು ಕಡಿಮೆ ಮಾಡುತ್ತದೆ.");

        // Notifications
        translationMap.put("Priority clearance completed at Brigade Road. Hotspot closed.", 
                "ಬ್ರಿಗೇಡ್ ರಸ್ತೆಯಲ್ಲಿ ಆದ್ಯತೆಯ ತೆರವು ಪೂರ್ಣಗೊಂಡಿದೆ. ಹಾಟ್‌ಸ್ಪಾಟ್ ಮುಚ್ಚಲಾಗಿದೆ.");
        translationMap.put("New high-risk zone predicted at Koramangala 5th Block for 12:30 PM.", 
                "ಮಧ್ಯಾಹ್ನ 12:30 ಕ್ಕೆ ಕೋರಮಂಗಲ 5 ನೇ ಬ್ಲಾಕ್‌ನಲ್ಲಿ ಹೊಸ ಹೆಚ್ಚಿನ ಅಪಾಯದ ವಲಯವನ್ನು ಊಹಿಸಲಾಗಿದೆ.");
        translationMap.put("Shift logs activated. Secure GPS connection established.", 
                "ಶಿಫ್ಟ್ ಲಾಗ್‌ಗಳನ್ನು ಸಕ್ರಿಯಗೊಳಿಸಲಾಗಿದೆ. ಸುರಕ್ಷಿತ ಜಿಪಿಎಸ್ ಸಂಪರ್ಕವನ್ನು ಸ್ಥಾಪಿಸಲಾಗಿದೆ.");
        translationMap.put("New Mission Assigned", "ಹೊಸ ಮಿಷನ್ ನಿಯೋಜಿಸಲಾಗಿದೆ");
        translationMap.put("Mission Completed", "ಮಿಷನ್ ಪೂರ್ಣಗೊಂಡಿದೆ");
        translationMap.put("Incident Cleared", "ಘಟನೆ ತೆರವುಗೊಳಿಸಲಾಗಿದೆ");
        translationMap.put("Badge Earned!", "ಬ್ಯಾಡ್ಜ್ ಗಳಿಸಲಾಗಿದೆ!");
        translationMap.put("Promotion Recommendation Logs", "ಬಡ್ತಿ ಶಿಫಾರಸು ಲಾಗ್‌ಗಳು");
        translationMap.put("Database Sync Completed", "ಡೇಟಾಬೇಸ್ ಸಿಂಕ್ ಪೂರ್ಣಗೊಂಡಿದೆ");
        translationMap.put("Shift Started", "ಶಿಫ್ಟ್ ಪ್ರಾರಂಭವಾಗಿದೆ");

        // Notification detail texts
        translationMap.put("KR Market Junction. Severity: 920. Priority deployment recommended.", 
                "ಕೆ ಆರ್ ಮಾರ್ಕೆಟ್ ಜಂಕ್ಷನ್. ತೀವ್ರತೆ: 920. ಆದ್ಯತೆಯ ನಿಯೋಜನೆ ಶಿಫಾರಸು ಮಾಡಲಾಗಿದೆ.");
        translationMap.put("Brigade Road Crossing cleared. Response: 2.4 min.", 
                "ಬ್ರಿಗೇಡ್ ರಸ್ತೆ ಕ್ರಾಸಿಂಗ್ ತೆರವುಗೊಳಿಸಲಾಗಿದೆ. ಪ್ರತಿಕ್ರಿಯೆ: 2.4 ನಿಮಿಷ.");
        translationMap.put("MG Road double parking cleared and ticketed.", 
                "ಎಂ ಜಿ ರಸ್ತೆ ಡಬಲ್ ಪಾರ್ಕಿಂಗ್ ತೆರವುಗೊಳಿಸಲಾಗಿದೆ ಮತ್ತು ದಂಡ ವಿಧಿಸಲಾಗಿದೆ.");
        translationMap.put("Rapid Responder badge unlocked for completing 50 missions.", 
                "50 ಮಿಷನ್‌ಗಳನ್ನು ಪೂರ್ಣಗೊಳಿಸಿದ್ದಕ್ಕಾಗಿ ರಾಪಿಡ್ ರೆಸ್ಪಾಂಡರ್ ಬ್ಯಾಡ್ಜ್ ಅನ್‌ಲಾಕ್ ಮಾಡಲಾಗಿದೆ.");
        translationMap.put("Reliable Officer badge unlocked. 96% completion rate achieved.", 
                "ವಿಶ್ವಾಸಾರ್ಹ ಅಧಿಕಾರಿ ಬ್ಯಾಡ್ಜ್ ಅನ್‌ಲಾಕ್ ಮಾಡಲಾಗಿದೆ. 96% ಪೂರ್ಣಗೊಳಿಸುವಿಕೆ ದರವನ್ನು ಸಾಧಿಸಲಾಗಿದೆ.");
        translationMap.put("Officer Arjun is recommended for ASI selection review committee.", 
                "ಅಧಿಕಾರಿ ಅರ್ಜುನ್ ಅವರನ್ನು ಎಎಸ್‌ಐ ಆಯ್ಕೆ ಪರಿಶೀಲನಾ ಸಮಿತಿಗೆ ಶಿಫಾರಸು ಮಾಡಲಾಗಿದೆ.");
        translationMap.put("Shift logs synced with BTP Central Server.", 
                "ಶಿಫ್ಟ್ ಲಾಗ್‌ಗಳನ್ನು ಬಿಟಿಪಿ ಕೇಂದ್ರ ಸರ್ವರ್‌ನೊಂದಿಗೆ ಸಿಂಕ್ ಮಾಡಲಾಗಿದೆ.");
        translationMap.put("GPS connectivity logged and verified.", 
                "ಜಿಪಿಎಸ್ ಸಂಪರ್ಕವನ್ನು ಲಾಗ್ ಮಾಡಲಾಗಿದೆ ಮತ್ತು ಪರಿಶೀಲಿಸಲಾಗಿದೆ.");

        // Notification Time intervals
        translationMap.put("2 min ago", "2 ನಿಮಿಷಗಳ ಹಿಂದೆ");
        translationMap.put("1 hour ago", "1 ಗಂಟೆಯ ಹಿಂದೆ");
        translationMap.put("2 hours ago", "2 ಗಂಟೆಗಳ ಹಿಂದೆ");
        translationMap.put("3 hours ago", "3 ಗಂಟೆಗಳ ಹಿಂದೆ");
        translationMap.put("4 hours ago", "4 ಗಂಟೆಗಳ ಹಿಂದೆ");
        translationMap.put("5 hours ago", "5 ಗಂಟೆಗಳ ಹಿಂದೆ");
        translationMap.put("8 hours ago", "8 ಗಂಟೆಗಳ ಹಿಂದೆ");
        translationMap.put("1 day ago", "1 ದಿನದ ಹಿಂದೆ");

        // AI Copilot Static Greetings & Suggestions
        translationMap.put("Hello Officer Arjun! I am your AI Copilot. How can I assist you with your duty today?", 
                "ಹಲೋ ಅಧಿಕಾರಿ ಅರ್ಜುನ್! ನಾನು ನಿಮ್ಮ ಎಐ ಕೋಪೈಲಟ್. ಇಂದು ನಿಮ್ಮ ಕರ್ತವ್ಯದಲ್ಲಿ ನಾನು ನಿಮಗೆ ಹೇಗೆ ಸಹಾಯ ಮಾಡಲಿ?");
        translationMap.put("Why is KR Market critical?", "ಕೆ ಆರ್ ಮಾರ್ಕೆಟ್ ಏಕೆ ಗಂಭೀರವಾಗಿದೆ?");
        translationMap.put("Top hotspots?", "ಉನ್ನತ ಹಾಟ್‌ಸ್ಪಾಟ್‌ಗಳು?");
        translationMap.put("Most risky vehicle?", "ಅತ್ಯಂತ ಅಪಾಯಕಾರಿ ವಾಹನ?");
        translationMap.put("My performance?", "ನನ್ನ ಕಾರ್ಯಕ್ಷಮತೆ?");

        // AI Copilot Responses
        translationMap.put("KR Market Junction recorded 212 parking violations. Large vehicles (buses and trucks) blocking lanes contributed significantly to the congestion. Severity Score: 920.", 
                "ಕೆ ಆರ್ ಮಾರ್ಕೆಟ್ ಜಂಕ್ಷನ್ 212 ಪಾರ್ಕಿಂಗ್ ಉಲ್ಲಂಘನೆಗಳನ್ನು ದಾಖಲಿಸಿದೆ. ಲೇನ್‌ಗಳನ್ನು ನಿರ್ಬಂಧಿಸುವ ದೊಡ್ಡ ವಾಹನಗಳು (ಬಸ್‌ಗಳು ಮತ್ತು ಟ್ರಕ್‌ಗಳು) ದಟ್ಟಣೆಗೆ ಗಮನಾರ್ಹ ಕೊಡುಗೆ ನೀಡಿವೆ. ತೀವ್ರತೆಯ ಸ್ಕೋರ್: 920.");
        translationMap.put("Here are the active hotspots in your division:\n1. KR Market Junction (Critical - 920)\n2. Majestic Area (High - 870)\n3. Commercial Street (High - 710)\n4. Shivajinagar (Medium - 480).", 
                "ನಿಮ್ಮ ವಿಭಾಗದಲ್ಲಿ ಸಕ್ರಿಯ ಹಾಟ್‌ಸ್ಪಾಟ್‌ಗಳು ಇಲ್ಲಿವೆ:\n1. ಕೆ ಆರ್ ಮಾರ್ಕೆಟ್ ಜಂಕ್ಷನ್ (ಅತಿ ಗಂಭೀರ - 920)\n2. ಮೆಜೆಸ್ಟಿಕ್ ಪ್ರದೇಶ (ಹೆಚ್ಚು - 870)\n3. ಕಮರ್ಷಿಯಲ್ ಸ್ಟ್ರೀಟ್ (ಹೆಚ್ಚು - 710)\n4. ಶಿವಾಜಿನಗರ (ಮಧ್ಯಮ - 480).");
        translationMap.put("Buses and Heavy Commercial Vehicles are recorded as the highest risk vehicle classes, causing severe bottleneck gridlock in active loading zones.", 
                "ಬಸ್‌ಗಳು ಮತ್ತು ಭಾರೀ ವಾಣಿಜ್ಯ ವಾಹನಗಳನ್ನು ಅತ್ಯಂತ ಹೆಚ್ಚಿನ ಅಪಾಯದ ವಾಹನ ವರ್ಗಗಳಾಗಿ ದಾಖಲಿಸಲಾಗಿದೆ, ಇದು ಸಕ್ರಿಯ ಲೋಡಿಂಗ್ ವಲಯಗಳಲ್ಲಿ ತೀವ್ರವಾದ ಬಾಟಲ್‌ನೆಕ್ ಗ್ರಿಡ್‌ಲಾಕ್‌ಗೆ ಕಾರಣವಾಗುತ್ತದೆ.");
        translationMap.put("Officer Arjun, your performance score is at 92% (Rank 4th) with a 95% reliability rating. Keep up the excellent work!", 
                "ಅಧಿಕಾರಿ ಅರ್ಜುನ್, ನಿಮ್ಮ ಕಾರ್ಯಕ್ಷಮತೆಯ ಸ್ಕೋರ್ 92% (4 ನೇ ಶ್ರೇಣಿ) ಮತ್ತು 95% ವಿಶ್ವಾಸಾರ್ಹತೆಯ ರೇಟಿಂಗ್‌ನಲ್ಲಿದೆ. ಅತ್ಯುತ್ತಮ ಕೆಲಸವನ್ನು ಮುಂದುವರೆಸಿ!");
        translationMap.put("A critical hotspot zone is forming near KR Market Junction (1.2 km away). AI recommends immediate deployment.", 
                "ಕೆ ಆರ್ ಮಾರ್ಕೆಟ್ ಜಂಕ್ಷನ್ ಹತ್ತಿರ (1.2 ಕಿಮೀ ದೂರ) ಒಂದು ಗಂಭೀರ ಹಾಟ್‌ಸ್ಪಾಟ್ ವಲಯವು ರೂಪುಗೊಳ್ಳುತ್ತಿದೆ. ತಕ್ಷಣದ ನಿಯೋಜನೆಯನ್ನು ಎಐ ಶಿಫಾರಸು ಮಾಡುತ್ತದೆ.");
    }

    public static String translate(String input, boolean isKannada) {
        if (input == null) return "";
        if (!isKannada) return input;

        // Exact match
        String exact = translationMap.get(input.trim());
        if (exact != null) {
            return exact;
        }

        // Substring / dynamic content translation for logs or concatenated strings
        String result = input;
        
        // Dynamic logs from DB (e.g., "Officer cleared violation at MG Road Junction")
        if (result.startsWith("Officer cleared violation at ")) {
            String loc = result.substring("Officer cleared violation at ".length());
            String locTranslated = translate(loc, true);
            return "ಅಧಿಕಾರಿ " + locTranslated + " ನಲ್ಲಿ ಉಲ್ಲಂಘನೆಯನ್ನು ತೆರವುಗೊಳಿಸಿದ್ದಾರೆ";
        }
        
        if (result.startsWith("Declined ")) {
            // e.g. "Declined MG Road Junction. Auditing reason: Emergency"
            String rest = result.substring("Declined ".length());
            int idx = rest.indexOf(". Auditing reason: ");
            if (idx != -1) {
                String loc = rest.substring(0, idx);
                String reason = rest.substring(idx + ". Auditing reason: ".length());
                String locTranslated = translate(loc, true);
                String reasonTranslated = translate(reason, true);
                return "ತಿರಸ್ಕರಿಸಲಾಗಿದೆ " + locTranslated + ". ಆಡಿಟಿಂಗ್ ಕಾರಣ: " + reasonTranslated;
            }
        }

        if (result.startsWith("I have analyzed the Bengaluru traffic database: ")) {
            String q = result.substring("I have analyzed the Bengaluru traffic database: ".length());
            int idx = q.indexOf(". There is general congestion. Let me know if you want statistics on vehicles or hotspots.");
            if (idx != -1) {
                String queryText = q.substring(0, idx);
                return "ನಾನು ಬೆಂಗಳೂರು ಟ್ರಾಫಿಕ್ ಡೇಟಾಬೇಸ್ ಅನ್ನು ವಿಶ್ಲೇಷಿಸಿದ್ದೇನೆ: " + queryText + ". ಸಾಮಾನ್ಯ ದಟ್ಟಣೆ ಇದೆ. ವಾಹನಗಳು ಅಥವಾ ಹಾಟ್‌ಸ್ಪಾಟ್‌ಗಳ ಅಂಕಿಅಂಶಗಳು ಬೇಕಾದರೆ ನನಗೆ ತಿಳಿಸಿ.";
            }
        }

        // Check if it matches parts of strings and translate them recursively
        for (Map.Entry<String, String> entry : translationMap.entrySet()) {
            if (result.contains(entry.getKey())) {
                result = result.replace(entry.getKey(), entry.getValue());
            }
        }

        return result;
    }
}
