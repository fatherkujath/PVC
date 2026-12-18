import SwiftUI
import WebKit
import AVFoundation

struct YouTubePlayerView: View {
    let video: YouTubeVideo

    var body: some View {
        ScrollView {
            VStack(spacing: 0) {
                YouTubeWebView(videoID: video.id)
                    .aspectRatio(16.0/9.0, contentMode: .fit)
                    .frame(maxWidth: .infinity)
                    .background(.black)

                VStack(alignment: .leading, spacing: 16) {
                    Text(video.title)
                        .font(.title3.bold())

                    HStack(spacing: 16) {
                        Label(video.channelTitle, systemImage: "person.circle.fill")
                            .font(.subheadline)
                            .foregroundStyle(.secondary)

                        Label {
                            Text(video.publishedAt, format: .dateTime.month(.abbreviated).day().year())
                        } icon: {
                            Image(systemName: "calendar")
                        }
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                    }

                    if video.isLive {
                        HStack(spacing: 6) {
                            Circle()
                                .fill(.red)
                                .frame(width: 8, height: 8)
                            Text("LIVE")
                                .font(.caption.weight(.heavy))
                                .tracking(1)
                        }
                        .foregroundStyle(.red)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 6)
                        .background(.red.opacity(0.12))
                        .clipShape(Capsule())
                    }

                    Divider()

                    if !video.description.isEmpty {
                        Text(video.description)
                            .font(.subheadline)
                            .foregroundStyle(.secondary)
                            .lineSpacing(4)
                    }

                    if let url = video.youtubeURL {
                        ShareLink(item: url) {
                            Label("Share Sermon", systemImage: "square.and.arrow.up")
                                .font(.subheadline.weight(.semibold))
                                .foregroundStyle(Theme.pineLight)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 14)
                                .background(Theme.pineLight.opacity(0.12))
                                .clipShape(.rect(cornerRadius: 12))
                        }
                    }
                }
                .padding(20)
            }
        }
        .background(Color(.systemBackground))
        .navigationTitle("Now Playing")
        .navigationBarTitleDisplayMode(.inline)
        .onAppear {
            // Scope sermon notes to the video being watched.
            SermonNotesStore.shared.setActiveSermon(video)
        }
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                if let url = video.youtubeURL {
                    ShareLink(item: url) {
                        Image(systemName: "square.and.arrow.up")
                    }
                }
            }
        }
    }
}

struct YouTubeWebView: UIViewRepresentable {
    let videoID: String

    func makeCoordinator() -> Coordinator {
        Coordinator()
    }

    func makeUIView(context: Context) -> WKWebView {
        let config = WKWebViewConfiguration()
        config.allowsInlineMediaPlayback = true
        config.allowsPictureInPictureMediaPlayback = true
        config.mediaTypesRequiringUserActionForPlayback = []
        let webView = WKWebView(frame: .zero, configuration: config)
        webView.scrollView.isScrollEnabled = false
        webView.scrollView.bounces = false
        webView.isOpaque = false
        webView.backgroundColor = .black
        webView.scrollView.backgroundColor = .black

        try? AVAudioSession.sharedInstance().setCategory(.playback, mode: .moviePlayback)
        try? AVAudioSession.sharedInstance().setActive(true)

        context.coordinator.loadedVideoID = nil
        return webView
    }

    func updateUIView(_ webView: WKWebView, context: Context) {
        guard context.coordinator.loadedVideoID != videoID else { return }
        context.coordinator.loadedVideoID = videoID

        guard let url = URL(string: "https://www.youtube.com/embed/\(videoID)?playsinline=1&rel=0&modestbranding=1&autoplay=1&fs=1") else { return }
        var request = URLRequest(url: url)
        request.setValue("https://www.youtube.com", forHTTPHeaderField: "Referer")
        webView.load(request)
    }

    class Coordinator {
        var loadedVideoID: String?
    }
}
