import SwiftUI
import WebKit

struct GiveView: View {
    @State private var isLoading: Bool = true

    private let givingURL = URL(string: "https://donate.overflow.co/pinevalleychurch")!

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 24) {
                    headerSection
                    embeddedGiving
                    otherWaysSection
                    taxNote
                }
                .padding(.horizontal, 20)
                .padding(.bottom, 40)
            }
            .background(Color(.systemBackground))
            .navigationTitle("Give")
        }
    }

    private var headerSection: some View {
        VStack(spacing: 10) {
            Image(systemName: "heart.circle.fill")
                .font(.system(size: 48))
                .foregroundStyle(Theme.pineLight)
                .symbolEffect(.pulse)

            Text("Make a Gift")
                .font(.title2.bold())

            Text("Your generosity supports the ministries of Pine Valley Church — from Sunday services to community outreach in Bayfield and throughout Southwest Colorado.")
                .font(.subheadline)
                .foregroundStyle(.secondary)
                .multilineTextAlignment(.center)
                .lineSpacing(2)
        }
        .padding(.top, 8)
    }

    private var embeddedGiving: some View {
        VStack(spacing: 8) {
            ZStack {
                GivingWebView(url: givingURL, isLoading: $isLoading)
                    .frame(height: 620)
                    .clipShape(.rect(cornerRadius: 16))
                    .overlay(
                        RoundedRectangle(cornerRadius: 16)
                            .stroke(Color(.separator).opacity(0.5), lineWidth: 1)
                    )

                if isLoading {
                    VStack(spacing: 10) {
                        ProgressView()
                        Text("Loading secure giving…")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }
                }
            }

            HStack(spacing: 6) {
                Image(systemName: "lock.fill")
                    .font(.caption2)
                Text("Secure giving powered by Overflow")
                    .font(.caption)
            }
            .foregroundStyle(.tertiary)
        }
    }

    private var otherWaysSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Other Ways to Give")
                .font(.headline)

            VStack(spacing: 8) {
                otherWayRow(icon: "envelope.fill", title: "Mail a Check", subtitle: "Pine Valley Church, P.O. Box 740, Bayfield, CO 81122")
                otherWayRow(icon: "building.columns.fill", title: "In Person", subtitle: "Drop off during Sunday services at 8:30 AM or 10:30 AM")
            }
        }
    }

    private var taxNote: some View {
        HStack(spacing: 10) {
            Image(systemName: "checkmark.seal.fill")
                .foregroundStyle(Theme.pineLight)
            Text("Pine Valley Church is a 501(c)(3) tax-deductible organization. All donations are tax-deductible to the fullest extent of the law.")
                .font(.caption)
                .foregroundStyle(.secondary)
                .lineSpacing(2)
        }
        .padding(14)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 12))
    }

    private func otherWayRow(icon: String, title: String, subtitle: String) -> some View {
        HStack(spacing: 12) {
            Image(systemName: icon)
                .font(.body)
                .foregroundStyle(Theme.pineLight)
                .frame(width: 28)

            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.subheadline.weight(.medium))
                Text(subtitle)
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }

            Spacer()
        }
        .padding(12)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 10))
    }
}

private struct GivingWebView: UIViewRepresentable {
    let url: URL
    @Binding var isLoading: Bool

    func makeCoordinator() -> Coordinator { Coordinator(self) }

    func makeUIView(context: Context) -> WKWebView {
        let config = WKWebViewConfiguration()
        config.allowsInlineMediaPlayback = true
        let webView = WKWebView(frame: .zero, configuration: config)
        webView.navigationDelegate = context.coordinator
        webView.scrollView.bounces = true
        webView.backgroundColor = .clear
        webView.isOpaque = false
        webView.load(URLRequest(url: url))
        return webView
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}

    final class Coordinator: NSObject, WKNavigationDelegate {
        let parent: GivingWebView
        init(_ parent: GivingWebView) { self.parent = parent }

        nonisolated func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
            Task { @MainActor in self.parent.isLoading = false }
        }

        nonisolated func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) {
            Task { @MainActor in self.parent.isLoading = false }
        }

        nonisolated func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) {
            Task { @MainActor in self.parent.isLoading = false }
        }
    }
}
