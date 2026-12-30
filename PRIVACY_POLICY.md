# Privacy Policy for Tech Vehicle

**Last Updated:** October 26, 2026  
**Effective Date:** October 26, 2026  
**Application Name:** Tech Vehicle  
**Package / Application ID:** `com.aistudio.applet.xoeeupv`  
**Developer Contact:** techvehiclesupport@gmail.com  

---

## 1. Introduction & Overview

Welcome to **Tech Vehicle** ("we", "our", or "us"). We respect your privacy and are committed to protecting any personal and technical data you share while using our mobile application.

This Privacy Policy explains what information we collect, why we collect it, how it is processed and secured, and your rights regarding your data in compliance with the **Google Play Developer Program Policies**, the **General Data Protection Regulation (GDPR)**, the **California Consumer Privacy Act (CCPA)**, and applicable data protection regulations.

By downloading, installing, or using the Tech Vehicle application, you consent to the practices described in this Privacy Policy.

---

## 2. Information We Collect

### A. Information You Provide Directly
* **Account Information:** When you sign in using Google Sign-In, we receive your basic public profile information (such as your Google user ID, display name, and email address). We use this to identify your account, secure your garage records, and isolate your vehicle dossiers.
* **Garage & Fleet Data:** Information about vehicles and heavy machinery you choose to record, including vehicle identification numbers (VIN), serial numbers, make, model, year, service histories, maintenance logs, and component notes.
* **Diagnostic Dossiers & Notes:** Diagnostic Trouble Codes (DTCs), inspection symptoms, and repair action logs created by you during workshop troubleshooting.

### B. Hardware & Sensor Data (Device Permissions)
* **Camera Access (`android.permission.CAMERA`):** Tech Vehicle includes an Engine Bay Camera Scanner feature. If you grant camera permission, the camera is used strictly to capture live images of vehicle components (e.g., turbochargers, belts, connectors, valves, hydraulic lines) to identify component wear, leaks, or mechanical defects. Images captured during scanning are processed for diagnostic analysis and are not transmitted or sold to third-party data brokers. Camera access is completely optional; you may deny camera permission and still use all manual DTC lookups, manuals, and repair calculators.

### C. Automatically Collected Information
* **Device & Telemetry Information:** Technical diagnostic data such as device model, operating system version, app version, language, and network connection status (`INTERNET`, `ACCESS_NETWORK_STATE`), used solely to ensure stable connectivity to cloud databases and crash prevention.

---

## 3. How We Use Your Information

We use the collected information for the following specific purposes:
1. **To Provide Core App Functionality:** Authenticating your session, storing your fleet/garage inventory, and saving your active repair dossiers.
2. **AI-Assisted Diagnostic Analysis:** When you utilize the Engine Bay Camera Scanner or AI Diagnostic assistant, relevant technical inputs (DTC codes, symptoms, or component photos) are processed via Google Gemini API to return diagnostic troubleshooting steps, potential root causes, and repair advice.
3. **Multi-Vendor Parts Catalog & Search:** Matching technical vehicle part numbers with OEM specifications and cross-reference catalogs.
4. **Data Security & Integrity:** Enforcing zero-trust security rules so that only you have read and write access to your private fleet and diagnostic dossiers.

---

## 4. Third-Party Services & Data Processors

Tech Vehicle integrates with industry-standard, secure service providers to deliver cloud database, authentication, and diagnostic AI functionality:

1. **Google Firebase Authentication & Cloud Firestore (Google LLC)**
   * **Purpose:** User authentication via Google Sign-In and cloud persistence for vehicle records, bookmarks, and diagnostics.
   * **Data Handled:** User ID, email, vehicle records, diagnostic dossiers.
   * **Privacy Policy:** [Google Privacy Policy](https://policies.google.com/privacy) | [Firebase Data & Privacy](https://firebase.google.com/support/privacy)

2. **Google Gemini API (Google LLC)**
   * **Purpose:** Processing vehicle component inspection photos and DTC diagnostic context to assist workshop mechanics with technical explanations.
   * **Data Handled:** Diagnostic text queries, captured component inspection images.
   * **Privacy Policy:** [Google Generative AI Privacy Terms](https://policies.google.com/privacy)

3. **External Parts & Service Links**
   * The app may provide direct links or phone dialer shortcuts to external marketplace vendors (such as JCB parts, OEM catalogs, or roadside assistance). Interacting with external websites or dialers is subject to the respective external provider's privacy practices.

---

## 5. Data Storage, Security & Retention

* **Storage & Encryption:** All cloud data stored in Firebase Firestore is encrypted in transit using industry-standard TLS/SSL cryptographic protocols and encrypted at rest on Google Cloud servers.
* **Per-User Isolation:** Firebase security rules enforce strict ownership boundaries (`request.auth.uid == userId`). No user can access or view another user's fleet records or repair dossiers.
* **Data Retention:** We retain your account data and vehicle records only for as long as your account is active. If you delete vehicle records or dossiers within the app, they are permanently removed from Firestore.

---

## 6. User Rights & Data Deletion

You have the following rights regarding your personal and technical data:
* **Access & Portability:** You can review your saved vehicles, maintenance history, and repair dossiers directly in the Garage Vault screen at any time.
* **Modification & Deletion:** You may modify or delete any vehicle or dossier directly within the app.
* **Account & Complete Data Deletion:** In accordance with Google Play data deletion policies, you can request complete erasure of your account and all associated cloud records by emailing **dsd00786@gmail.com** with the subject line "Data Deletion Request" from your registered account email. All associated data will be deleted within 30 days of verification.

---

## 7. Children's Privacy

Tech Vehicle is an industrial and automotive diagnostic tool intended for professional mechanics, fleet managers, and vehicle operators. The app does not target, knowingly collect, or solicit personal information from children under the age of 13 (or under 16 in the European Union). If we become aware that personal information from a child has been collected, we will take immediate steps to delete that data.

---

## 8. Changes to This Privacy Policy

We may update this Privacy Policy from time to time to reflect changes in our app features, legal requirements, or security standards. We will notify users of any material changes by updating the "Last Updated" date at the top of this document and through an announcement in the application.

---

## 9. Contact Us

If you have questions, comments, or concerns regarding this Privacy Policy, or if you wish to exercise your data protection rights, please contact our privacy representative:

* **Email:** techvehiclesupport@gmail.com  
* **Application:** Tech Vehicle (`com.aistudio.applet.xoeeupv`)  
* **Support Inquiries:**techvehiclesupport@gmail.com  
