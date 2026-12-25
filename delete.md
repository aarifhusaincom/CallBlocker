यहाँ **Antidote** के लिए अपडेट की गई **Privacy Policy** है, जिसमें आपकी दी गई चारों permissions (`READ_CONTACTS`, `READ_CALL_LOG`, `WRITE_CALL_LOG`, और `POST_NOTIFICATIONS`) को Google Play Console के review के हिसाब से स्पष्ट रूप से समझाया गया है।

---

### Updated Privacy Policy (Ready-to-Use)

**Privacy Policy for Antidote**

**Effective Date:** December 26, 2026  
**Developer:** Aarif Husain  
**Contact Email:** aarif7007@gmail.com

**1. Overview**  
Antidote ("we," "our," or "the app") is an offline call-blocking utility for Android. We respect your privacy and are committed to protecting it. Antidote does not connect to the internet, does not collect personal information, and does not share or sell any user data with third parties.

**2. Information We Do Not Collect**  
Antidote does not collect, transmit, store on external servers, or share any personal data, including:
* Phone numbers, call logs, or call histories
* Contact lists
* Device identifiers or location data
* Usage analytics, diagnostic logs, or crash reports

**3. Permissions and How They Are Used**  
To deliver its core call-blocking and local call-management features, Antidote requests the following permissions and system role. Every operation takes place locally on your device:

* **Caller ID & Spam App Role (`CallScreeningService`):** Used exclusively on-device to screen incoming calls, block unknown numbers or user-defined number series, and apply your chosen call-handling preference (disconnecting silently in the background or allowing calls to ring).
* **`READ_CONTACTS`:** Used solely on-device to check whether an incoming call is from a saved contact or an unknown number. Your contacts are never copied, stored externally, or uploaded anywhere.
* **`READ_CALL_LOG`:** Used locally to identify and read recent blocked call entries so the app can manage and display relevant blocked-call information within the app according to your settings.
* **`WRITE_CALL_LOG`:** Used strictly on-device when enabled by your settings to remove or hide blocked call entries from the phone’s default dialer call log. No other call records are modified or exported.
* **`POST_NOTIFICATIONS`:** Used solely to display local notifications related to app activity, such as alerts about blocked calls or important service status updates.

**4. Local Data Storage & Deletion**  
All app data—including your custom blocked number series, preferences, and in-app blocked call logs—is stored locally on your device's internal storage.
* Because there are no external servers or cloud sync, you remain in complete control of your data.
* Clearing the app's storage or uninstalling **Antidote** permanently deletes all locally stored data.

**5. Third-Party Services & Ads**  
Antidote contains no advertisements, no third-party analytics SDKs, and no external trackers.

**6. Children’s Privacy**  
Antidote does not knowingly collect any personal information from anyone, including children under the age of 13.

**7. Changes to This Privacy Policy**  
If we update this Privacy Policy in future versions of the app, the revised policy will be posted on this page with an updated effective date.

**8. Contact Us**  
If you have any questions about this Privacy Policy or the app, please contact us at: **aarif7007@gmail.com**

---

### Google Play Console Review के लिए एक ज़रूरी टिप

चूंकि आप `READ_CALL_LOG` और `WRITE_CALL_LOG` दोनों रख रहे हैं, इसलिए **Permissions Declaration Form** भरते समय:
* यह स्पष्ट रूप से लिखें कि app **100% offline** है और इन permissions का उपयोग सिर्फ़ user के device पर blocked calls को manage करने और system call log से remove करने के लिए किया जाता है।
* Play Console एक छोटा **demo video** मांग सकता है—उसमें साफ़ दिखाएं कि user को permission मांगने से पहले in-app prompt/disclosure दिख रहा है और permission मिलने के बाद app के अंदर blocked log व call log removal कैसे काम करता है।