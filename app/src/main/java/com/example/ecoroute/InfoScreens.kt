package com.example.ecoroute

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecoroute.ui.theme.AuthGreen
import com.example.ecoroute.ui.theme.PageBackground
import com.example.ecoroute.ui.theme.TextDark

data class InfoSection(val heading: String?, val body: String)

// One reusable page for About, Terms, and Privacy
@Composable
fun InfoScreen(title: String, sections: List<InfoSection>, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        AppHeader(title = title, onBack = onBack) // header with back arrow

        Column(
            modifier = Modifier
                .weight(1f)  // fills the space above the bottom bar
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())   // long text can be scrolled
                .padding(20.dp)
        ) {
            sections.forEach { section ->
                // show the heading only if there is one
                if (section.heading != null) {
                    Text(
                        text = section.heading,
                        color = AuthGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                // the paragraph (\n\n = blank line between paragraphs)
                Text(text = section.body, color = TextDark, fontSize = 12.sp, lineHeight = 18.sp)
                Spacer(modifier = Modifier.height(18.dp))    // space before the next section
            }
        }
    }
}

// ---------- About EcoRoute text ----------
val aboutSections = listOf(
    InfoSection(null,
        "EcoRoute is a mobile application and decision-support system designed to address waste management challenges in Valenzuela City. By connecting residents directly with local government units (LGUs), EcoRoute streamlines waste reporting, optimizes collection efforts, and fosters sustainable community habits."),
    InfoSection("The Challenge",
        "In Valenzuela City, improper waste disposal, waste accumulation, and limited public awareness present ongoing environmental challenges. Unaddressed waste impacts public health, local hygiene, and community well-being. EcoRoute was built to bridge the gap between residents and local authorities to create a cleaner environment together."),
    InfoSection("Key Features & How It Works",
        "• Real-Time Resident Reporting: Residents can easily report waste-related issues directly to local government units with accurate location tracking.\n\n" +
                "• Coordinated Waste Collection: Authorized personnel receive reports to identify, prioritize, and manage waste collection efficiently.\n\n" +
                "• Data-Driven Community Education: The system tracks reports across barangays to highlight high-need areas where targeted waste management seminars and workshops can be held."),
    InfoSection("Our Mission & Goals",
        "• Encourage Community Action: Empower residents to take an active role in keeping their neighborhoods clean.\n\n" +
                "• Optimize Local Services: Aid local officials in identifying high-density waste areas and streamlining collection routes.\n\n" +
                "• Promote Environmental Awareness: Educate communities on proper waste disposal practices and sustainable waste management.")
)

// ---------- Terms and Conditions text ----------
val termsSections = listOf(
    // intro paragraph, no heading
    InfoSection(
        null,
        "Welcome to EcoRoute! These Terms and Conditions govern your access to and use of the EcoRoute mobile application and decision support system. By downloading, registering for, or using EcoRoute, you agree to be bound by these Terms. If you do not agree to these Terms, please do not use the Application."
    ),
    InfoSection(
        "1. About the Service",
        "EcoRoute is a mobile application decision support system designed for residents and authorized local government unit (LGU) personnel in Valenzuela City. The Application allows residents to report waste-related concerns to aid local officials in identifying report locations, coordinating collection efforts, and targeting barangays for educational environmental seminars."
    ),
    InfoSection(
        "2. User Accounts & Eligibility",
        "Eligibility: You must be a resident, property owner, or authorized representative in Valenzuela City or an authorized local government representative to use the reporting features.\n\n" +
                "Account Security: You are responsible for maintaining the confidentiality of your login credentials and for all activities conducted under your account.\n\n" +
                "Accuracy of Information: You agree to provide accurate, current, and complete information during registration and while submitting reports."
    ),
    InfoSection(
        "3. Acceptable Use & User Conduct",
        "EcoRoute is intended solely for community participation and environmental management. You agree not to:\n\n" +
                "• Submit false, misleading, fraudulent, or duplicate waste reports.\n\n" +
                "• Upload inappropriate, offensive, abusive, defamatory, or obscene images or text.\n\n" +
                "• Report emergencies or urgent hazards requiring immediate emergency services (e.g., fires, chemical spills) through the Application. Use official emergency hotlines instead.\n\n" +
                "• Misuse location tagging or manipulate GPS data.\n\n" +
                "• Attempt to bypass security features, reverse-engineer, or disrupt the operation of the Application."
    ),
    InfoSection(
        "4. User-Submitted Content & Location Data",
        "Content Ownership & License: You retain full ownership of any photos, text, or details you submit. However, by uploading content, you grant EcoRoute and Valenzuela City officials permission to view, store, and use your reports without cost to facilitate local waste management and collection operations.\n\n" +
                "Location Data: Submitting a report requires sharing precise location data (GPS coordinates) to allow collection teams to locate reported sites accurately.\n\n" +
                "Public & LGU Visibility: Your reports, non-sensitive photos, and summary statistics by barangay may be viewed by authorized officials and displayed in combined community reports to support local planning and environmental analysis."
    ),
    InfoSection(
        "5. LGU Action & Service Disclaimer",
        "Decision Support Tool: EcoRoute functions as a reporting and management tool to support local authorities. While your reports help direct waste management efforts, submitting a report does not guarantee immediate cleanup or a fixed response time.\n\n" +
                // \" is how you type a quote mark inside a Kotlin string
                "Service Availability: The application is provided \"as is\" without guarantees regarding continuous app availability, response times, or specific cleanup outcomes by local government units."
    ),
    InfoSection(
        "6. Intellectual Property",
        "All logos, software code, user interface designs, and branding associated with EcoRoute are the property of the EcoRoute development team and/or the local governing authorities. You are granted a limited, non-transferable, non-sublicensable license to use the app for personal, non-commercial community reporting."
    ),
    InfoSection(
        "7. Account Termination",
        "We reserve the right to suspend or terminate user accounts immediately and without notice if a user violates these Terms, submits fraudulent reports, or engages in abusive behavior on the platform."
    ),
    InfoSection(
        "8. Limitation of Liability",
        "To the fullest extent permitted by law, EcoRoute, its developers, and associated local government entities shall not be liable for any direct, indirect, incidental, or consequential damages resulting from your use of, or inability to use, the Application or reliance on report outcomes."
    ),
    InfoSection(
        "9. Changes to These Terms",
        "We may update these Terms periodically to reflect changes in app functionality or legal requirements. Continued use of EcoRoute after any modifications constitutes your acceptance of the revised Terms."
    )
)

// ---------- Privacy Statements text ----------
// each InfoSection = (bold heading, paragraph text)
// \n\n = blank line between paragraphs, • = bullet, \" = a quote mark inside the text
val privacySections = listOf(
    // title + intro
    InfoSection(
        "PRIVACY POLICY",
        "Last updated November 08, 2026\n\n" +
                "This Privacy Notice for TBA Co. (\"we,\" \"us,\" or \"our\"), describes how and why we might access, collect, store, use, and/or share (\"process\") your personal information when you use our services (\"Services\"), including when you:\n\n" +
                "• Download and use our mobile application (EcoRoute), or any other application of ours that links to this Privacy Notice\n\n" +
                "• Use EcoRoute. A crowdsourced platform to minimize waste pollution. Under SDG 12: Responsible Consumption and Production, the local community is urged to participate and notify any waste related concerns in their area.\n\n" +
                "• Engage with us in other related ways, including any marketing or events\n\n" +
                "Questions or concerns? Reading this Privacy Notice will help you understand your privacy rights and choices. We are responsible for making decisions about how your personal information is processed. If you do not agree with our policies and practices, please do not use our Services. If you still have any questions or concerns, please contact us at johnarmanhizon@gmail.com."
    ),
    // the "Learn more..." link sentences are left out because they don't link anywhere in the app
    InfoSection(
        "SUMMARY OF KEY POINTS",
        "What personal information do we process? When you visit, use, or navigate our Services, we may process personal information depending on how you interact with us and the Services, the choices you make, and the products and features you use.\n\n" +
                "Do we process any sensitive personal information? Some of the information may be considered \"special\" or \"sensitive\" in certain jurisdictions, for example your racial or ethnic origins, sexual orientation, and religious beliefs. We do not process sensitive personal information.\n\n" +
                "Do we collect any information from third parties? We do not collect any information from third parties.\n\n" +
                "How do we process your information? We process your information to provide, improve, and administer our Services, communicate with you, for security and fraud prevention, and to comply with law. We may also process your information for other purposes with your consent. We process your information only when we have a valid legal reason to do so.\n\n" +
                "In what situations and with which parties do we share personal information? We may share information in specific situations and with specific third parties.\n\n" +
                "How do we keep your information safe? We have adequate organizational and technical processes and procedures in place to protect your personal information. However, no electronic transmission over the internet or information storage technology can be guaranteed to be 100% secure, so we cannot promise or guarantee that hackers, cybercriminals, or other unauthorized third parties will not be able to defeat our security and improperly collect, access, steal, or modify your information.\n\n" +
                "What are your rights? Depending on where you are located geographically, the applicable privacy law may mean you have certain rights regarding your personal information.\n\n" +
                "How do you exercise your rights? The easiest way to exercise your rights is by submitting a data subject access request, or by contacting us. We will consider and act upon any request in accordance with applicable data protection laws."
    ),
    InfoSection(
        "1. WHAT INFORMATION DO WE COLLECT?",
        "Personal information you disclose to us\n\n" +
                "In Short: We collect personal information that you provide to us.\n\n" +
                "We collect personal information that you voluntarily provide to us when you register on the Services, express an interest in obtaining information about us or our products and Services, when you participate in activities on the Services, or otherwise when you contact us.\n\n" +
                "Personal Information Provided by You. The personal information that we collect depends on the context of your interactions with us and the Services, the choices you make, and the products and features you use. The personal information we collect may include the following:\n\n" +
                "• phone numbers\n• email addresses\n• passwords\n• usernames\n\n" +
                "Sensitive Information. We do not process sensitive information.\n\n" +
                "Application Data. If you use our application(s), we also may collect the following information if you choose to provide us with access or permission:\n\n" +
                "• Geolocation Information. We may request access or permission to track location-based information from your mobile device, either continuously or while you are using our mobile application(s), to provide certain location-based services. If you wish to change our access or permissions, you may do so in your device's settings.\n\n" +
                "• Mobile Device Access. We may request access or permission to certain features from your mobile device, including your mobile device's camera, and other features. If you wish to change our access or permissions, you may do so in your device's settings.\n\n" +
                "• Push Notifications. We may request to send you push notifications regarding your account or certain features of the application(s). If you wish to opt out from receiving these types of communications, you may turn them off in your device's settings.\n\n" +
                "This information is primarily needed to maintain the security and operation of our application(s), for troubleshooting, and for our internal analytics and reporting purposes.\n\n" +
                "All personal information that you provide to us must be true, complete, and accurate, and you must notify us of any changes to such personal information.\n\n" +
                "Information automatically collected\n\n" +
                "In Short: Some information — such as your Internet Protocol (IP) address and/or browser and device characteristics — is collected automatically when you visit our Services.\n\n" +
                "We automatically collect certain information when you visit, use, or navigate the Services. This information does not reveal your specific identity (like your name or contact information) but may include device and usage information, such as your IP address, browser and device characteristics, operating system, language preferences, referring URLs, device name, country, location, information about how and when you use our Services, and other technical information. This information is primarily needed to maintain the security and operation of our Services, and for our internal analytics and reporting purposes.\n\n" +
                "The information we collect includes:\n\n" +
                "• Device Data. We collect device data such as information about your computer, phone, tablet, or other device you use to access the Services. Depending on the device used, this device data may include information such as your IP address (or proxy server), device and application identification numbers, location, browser type, hardware model, Internet service provider and/or mobile carrier, operating system, and system configuration information.\n\n" +
                "• Location Data. We collect location data such as information about your device's location, which can be either precise or imprecise. How much information we collect depends on the type and settings of the device you use to access the Services. For example, we may use GPS and other technologies to collect geolocation data that tells us your current location (based on your IP address). You can opt out of allowing us to collect this information either by refusing access to the information or by disabling your Location setting on your device. However, if you choose to opt out, you may not be able to use certain aspects of the Services."
    ),
    InfoSection(
        "2. HOW DO WE PROCESS YOUR INFORMATION?",
        "In Short: We process your information to provide, improve, and administer our Services, communicate with you, for security and fraud prevention, and to comply with law. We may also process your information for other purposes with your consent.\n\n" +
                "We process your personal information for a variety of reasons, depending on how you interact with our Services, including:\n\n" +
                "• To facilitate account creation and authentication and otherwise manage user accounts. We may process your information so you can create and log in to your account, as well as keep your account in working order.\n\n" +
                "• To respond to user inquiries/offer support to users. We may process your information to respond to your inquiries and solve any potential issues you might have with the requested service.\n\n" +
                "• To protect our Services. We may process your information as part of our efforts to keep our Services safe and secure, including fraud monitoring and prevention.\n\n" +
                "• To comply with our legal obligations. We may process your information to comply with our legal obligations, respond to legal requests, and exercise, establish, or defend our legal rights.\n\n" +
                "• Location Tracking. Allows the operators to locate the waste related concern."
    ),
    InfoSection(
        "3. WHEN AND WITH WHOM DO WE SHARE YOUR PERSONAL INFORMATION?",
        "In Short: We may share information in specific situations described in this section and/or with the following third parties.\n\n" +
                "We may need to share your personal information in the following situations:\n\n" +
                "• Business Transfers. We may share or transfer your information in connection with, or during negotiations of, any merger, sale of company assets, financing, or acquisition of all or a portion of our business to another company."
    ),
    InfoSection(
        "4. HOW LONG DO WE KEEP YOUR INFORMATION?",
        "In Short: We keep your information for as long as necessary to fulfill the purposes outlined in this Privacy Notice unless otherwise required by law.\n\n" +
                "We will only keep your personal information for as long as it is necessary for the purposes set out in this Privacy Notice, unless a longer retention period is required or permitted by law (such as tax, accounting, or other legal requirements). No purpose in this notice will require us keeping your personal information for longer than the period of time in which users have an account with us.\n\n" +
                "When we have no ongoing legitimate business need to process your personal information, we will either delete or anonymize such information, or, if this is not possible (for example, because your personal information has been stored in backup archives), then we will securely store your personal information and isolate it from any further processing until deletion is possible."
    ),
    InfoSection(
        "5. HOW DO WE KEEP YOUR INFORMATION SAFE?",
        "In Short: We aim to protect your personal information through a system of organizational and technical security measures.\n\n" +
                "We have implemented appropriate and reasonable technical and organizational security measures designed to protect the security of any personal information we process. However, despite our safeguards and efforts to secure your information, no electronic transmission over the Internet or information storage technology can be guaranteed to be 100% secure, so we cannot promise or guarantee that hackers, cybercriminals, or other unauthorized third parties will not be able to defeat our security and improperly collect, access, steal, or modify your information. Although we will do our best to protect your personal information, transmission of personal information to and from our Services is at your own risk. You should only access the Services within a secure environment."
    ),
    InfoSection(
        "6. DO WE COLLECT INFORMATION FROM MINORS?",
        "In Short: We do not knowingly collect data from or market to children under 18 years of age.\n\n" +
                "We do not knowingly collect, solicit data from, or market to children under 18 years of age, nor do we knowingly sell such personal information. By using the Services, you represent that you are at least 18 or that you are the parent or guardian of such a minor and consent to such minor dependent's use of the Services. If we learn that personal information from users less than 18 years of age has been collected, we will deactivate the account and take reasonable measures to promptly delete such data from our records. If you become aware of any data we may have collected from children under age 18, please contact us at johnarmanhizon@gmail.com."
    ),
    InfoSection(
        "7. WHAT ARE YOUR PRIVACY RIGHTS?",
        "In Short: You may review, change, or terminate your account at any time, depending on your country, province, or state of residence.\n\n" +
                "Withdrawing your consent: If we are relying on your consent to process your personal information, which may be express and/or implied consent depending on the applicable law, you have the right to withdraw your consent at any time. You can withdraw your consent at any time by contacting us by using the contact details provided in the section \"HOW CAN YOU CONTACT US ABOUT THIS NOTICE?\" below.\n\n" +
                "However, please note that this will not affect the lawfulness of the processing before its withdrawal nor, when applicable law allows, will it affect the processing of your personal information conducted in reliance on lawful processing grounds other than consent.\n\n" +
                "Account Information\n\n" +
                "If you would at any time like to review or change the information in your account or terminate your account, you can:\n\n" +
                "• Log in to your account settings and update your user account.\n\n" +
                "Upon your request to terminate your account, we will deactivate or delete your account and information from our active databases. However, we may retain some information in our files to prevent fraud, troubleshoot problems, assist with any investigations, enforce our legal terms and/or comply with applicable legal requirements.\n\n" +
                "If you have questions or comments about your privacy rights, you may email us at johnarmanhizon@gmail.com."
    ),
    InfoSection(
        "8. CONTROLS FOR DO-NOT-TRACK FEATURES",
        "Most web browsers and some mobile operating systems and mobile applications include a Do-Not-Track (\"DNT\") feature or setting you can activate to signal your privacy preference not to have data about your online browsing activities monitored and collected. At this stage, no uniform technology standard for recognizing and implementing DNT signals has been finalized. As such, we do not currently respond to DNT browser signals or any other mechanism that automatically communicates your choice not to be tracked online. If a standard for online tracking is adopted that we must follow in the future, we will inform you about that practice in a revised version of this Privacy Notice."
    ),
    InfoSection(
        "9. DO WE MAKE UPDATES TO THIS NOTICE?",
        "In Short: Yes, we will update this notice as necessary to stay compliant with relevant laws.\n\n" +
                "We may update this Privacy Notice from time to time. The updated version will be indicated by an updated \"Revised\" date at the top of this Privacy Notice. If we make material changes to this Privacy Notice, we may notify you either by prominently posting a notice of such changes or by directly sending you a notification. We encourage you to review this Privacy Notice frequently to be informed of how we are protecting your information."
    ),
    InfoSection(
        "10. HOW CAN YOU CONTACT US ABOUT THIS NOTICE?",
        "If you have questions or comments about this notice, you may email us at johnarmanhizon@gmail.com or contact us by post at:\n\n" +
                "TBA Co.\nLegitimate Add St.\nMaysan\nValenzuela City 1440\nPhilippines"
    ),
    InfoSection(
        "11. HOW CAN YOU REVIEW, UPDATE, OR DELETE THE DATA WE COLLECT FROM YOU?",
        "You have the right to request access to the personal information we collect from you, details about how we have processed it, correct inaccuracies, or delete your personal information. You may also have the right to withdraw your consent to our processing of your personal information. These rights may be limited in some circumstances by applicable law. To request to review, update, or delete your personal information, please fill out and submit a data subject access request."
    )
)