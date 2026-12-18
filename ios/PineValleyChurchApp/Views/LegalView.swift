import SwiftUI

/// In-app legal documents (Privacy Policy and Terms of Use) shown from the More tab.
/// Content reflects the app's actual data flows: form submissions via email, local-only
/// notes, and third-party embeds (YouTube, Overflow giving, Planning Center, API.Bible).
struct LegalView: View {
    enum Document {
        case privacy
        case terms

        var title: String {
            switch self {
            case .privacy: return "Privacy Policy"
            case .terms: return "Terms of Use"
            }
        }
    }

    let document: Document

    private struct Section {
        let heading: String
        let body: String
    }

    private var sections: [Section] {
        switch document {
        case .privacy: return Self.privacySections
        case .terms: return Self.termsSections
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 24) {
                Text("Last updated: September 8, 2026")
                    .font(.caption)
                    .foregroundStyle(.secondary)

                ForEach(Array(sections.enumerated()), id: \.offset) { _, section in
                    VStack(alignment: .leading, spacing: 8) {
                        Text(section.heading)
                            .font(.headline)
                        Text(section.body)
                            .font(.subheadline)
                            .foregroundStyle(.primary.opacity(0.85))
                            .lineSpacing(4)
                    }
                }

                VStack(alignment: .leading, spacing: 8) {
                    Text("Contact Us")
                        .font(.headline)
                    Text("Pine Valley Church\n1328 County Rd 501\nBayfield, CO 81122")
                        .font(.subheadline)
                        .foregroundStyle(.primary.opacity(0.85))
                        .lineSpacing(4)
                    Link("admin@pvc4sq.org", destination: URL(string: "mailto:admin@pvc4sq.org")!)
                        .font(.subheadline)
                }
            }
            .padding(20)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .background(Color(.systemGroupedBackground))
        .navigationTitle(document.title)
        .navigationBarTitleDisplayMode(.inline)
    }

    private static let privacySections: [Section] = [
        Section(
            heading: "Overview",
            body: """
            Pine Valley Church ("we," "us," or "our") respects your privacy. The Pine Valley Church App does not require an account, does not display advertising, and does not sell or rent your personal information. This policy explains what information the app handles and how it is used.
            """
        ),
        Section(
            heading: "Information You Submit",
            body: """
            When you use the contact or prayer request forms, you may choose to provide your name, email address, phone number, and a message. This information is sent directly to church staff by email so we can respond to you. Prayer and praise requests include a sharing selection you control — you decide whether a request stays private with pastors or is shared with the church family.
            """
        ),
        Section(
            heading: "Information Stored on Your Device",
            body: """
            Sermon notes and Bible notes you write are stored only on your device. They are not transmitted to the church or to us, and they are removed if you delete the app.
            """
        ),
        Section(
            heading: "Third-Party Services",
            body: """
            The app embeds content and services operated by third parties: YouTube for video playback (subject to Google's privacy policy), Overflow for online giving (payment information is collected and processed by Overflow under its own privacy policy — we never see your payment details), Planning Center for church content, and API.Bible for Scripture text. We do not control and are not responsible for the privacy practices of these providers.
            """
        ),
        Section(
            heading: "Data Sharing",
            body: """
            We share the information you submit only with church staff as needed to operate the app and respond to you. We do not share your information with advertisers, data brokers, or other third parties except the service providers described above and as required by law.
            """
        ),
        Section(
            heading: "Children's Privacy",
            body: """
            The app is a general-audience app intended for our congregation and community. We do not knowingly collect personal information from children under 13. If you believe a child has provided us personal information, contact us and we will delete it.
            """
        ),
        Section(
            heading: "Your Choices",
            body: """
            You may request that we delete information you submitted through the app, or ask any question about this policy, by emailing us. You can also remove locally stored notes at any time by deleting them in the app.
            """
        ),
        Section(
            heading: "Changes to This Policy",
            body: """
            We may update this policy from time to time. Changes will be posted in the app with an updated date, and continued use of the app after changes are posted means you accept the revised policy.
            """
        ),
    ]

    private static let termsSections: [Section] = [
        Section(
            heading: "Acceptance of Terms",
            body: """
            By using the Pine Valley Church App, you agree to these Terms of Use. If you do not agree, please do not use the app. These terms apply to your use of the app provided by Pine Valley Church, Bayfield, Colorado.
            """
        ),
        Section(
            heading: "Use of the App",
            body: """
            The app is provided for personal, non-commercial use in connection with the ministry of Pine Valley Church. You agree not to misuse the app, attempt to disrupt its operation, or use the forms or features to send unlawful, harassing, or inappropriate content.
            """
        ),
        Section(
            heading: "Content",
            body: """
            Sermons, devotional material, event information, and other content in the app are provided by Pine Valley Church and remain the property of the church or its licensors. Scripture quotations may be subject to the terms of the respective Bible translation publishers. You may not republish app content for commercial purposes without permission.
            """
        ),
        Section(
            heading: "Giving and Donations",
            body: """
            Online giving is processed by Overflow, a third-party payment provider, through its website or embedded form. Donations are not made through an Apple in-app purchase. Payment terms, fees, receipts, and tax-deductible records are governed by Overflow and Pine Valley Church's giving policies. If you have questions about a gift, contact the church office.
            """
        ),
        Section(
            heading: "Third-Party Links and Services",
            body: """
            The app links to or embeds third-party services such as YouTube, Overflow, Planning Center, and social media platforms. Your use of those services is governed by their own terms and policies. We are not responsible for third-party content or services.
            """
        ),
        Section(
            heading: "No Warranty",
            body: """
            The app and its content are provided "as is" and "as available" without warranties of any kind, express or implied, including availability, accuracy, or fitness for a particular purpose. Service times and event details may change; please confirm with the church office when in doubt.
            """
        ),
        Section(
            heading: "Limitation of Liability",
            body: """
            To the fullest extent permitted by law, Pine Valley Church will not be liable for any indirect, incidental, or consequential damages arising from your use of the app or reliance on its content.
            """
        ),
        Section(
            heading: "Changes to These Terms",
            body: """
            We may update these terms from time to time. Updated terms will be posted in the app with a new date, and continued use of the app means you accept the revised terms.
            """
        ),
    ]
}
