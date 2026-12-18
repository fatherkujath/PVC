import SwiftUI

struct AboutView: View {
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 32) {
                whoWeAreSection
                taglineCard
                visionCallDesireSection
                ourStorySection
                whatWeBelieveSection
                quickFactsSection
            }
            .padding(.horizontal, 20)
            .padding(.top, 8)
            .padding(.bottom, 40)
        }
        .background(Color(.systemBackground))
        .navigationTitle("About Us")
    }

    // MARK: - Who We Are

    private var whoWeAreSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionHeader(icon: "cross.fill", title: "Who We Are")

            Text("Pine Valley Church is a place where people can meet Jesus, engage in life-giving community, and everyone is welcome. We believe in creating a space where people can have authentic encounters with Christ, discover their gifts, and use them for God's glory.")
                .font(.body)
                .foregroundStyle(.secondary)
                .lineSpacing(3)

            Text("We're here to help people Know God, Find Freedom, Discover their Purpose, and Make a Difference.")
                .font(.body)
                .foregroundStyle(.primary)
                .lineSpacing(3)
                .padding(.top, 4)
        }
    }

    private var taglineCard: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text("OUR TAGLINE")
                .font(.caption)
                .fontWeight(.semibold)
                .tracking(2)
                .foregroundStyle(Theme.gold)

            (Text("Passionately Loving God ").italic().foregroundStyle(.secondary)
             + Text("and ").italic().foregroundStyle(.secondary)
             + Text("Genuinely Loving People").fontWeight(.bold).foregroundStyle(.primary))
                .font(.title3)
                .lineSpacing(4)
        }
        .padding(18)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            LinearGradient(
                colors: [Theme.pine.opacity(0.08), Theme.gold.opacity(0.10)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
        )
        .clipShape(.rect(cornerRadius: 16))
    }

    // MARK: - Vision / Call / Desire

    private var visionCallDesireSection: some View {
        VStack(alignment: .leading, spacing: 14) {
            sectionHeader(icon: "sparkles", title: "Vision, Call & Desire")

            visionCard(
                icon: "eye.fill",
                title: "Our Vision",
                text: "To make room — make room for God and His work and will, and to make room for people regardless of where they find themselves in life."
            )
            visionCard(
                icon: "megaphone.fill",
                title: "Our Call",
                text: "To love God and magnify Him in all things. To love others into His kingdom and make disciples of them."
            )
            visionCard(
                icon: "heart.fill",
                title: "Our Desire",
                text: "To be the kind of church the Bible describes — a church of relevant teaching, intimate worship, loving friendships, and sincere care for those in need."
            )
        }
    }

    // MARK: - Our Story (timeline)

    private var ourStorySection: some View {
        VStack(alignment: .leading, spacing: 14) {
            sectionHeader(icon: "book.closed.fill", title: "Our Story")
            Text("How God has built Pine Valley Church.")
                .font(.subheadline)
                .foregroundStyle(.secondary)

            VStack(spacing: 12) {
                timelineRow(
                    label: "1996",
                    title: "Founding",
                    body: "Pine Valley Church was founded by Pastors Bob and Eleanor Kujath along with about 70 people in Pine River Valley's bank lobby. After pastoring for over 18 years in Durango, and being out of ministry for 14 years, God called Bob and Eleanor back to southwest Colorado and they started Pine Valley Church in October of 1996."
                )
                timelineRow(
                    label: "2000",
                    title: "Our Facility",
                    body: "It grew quickly and in 2000, we dedicated our current facility to the Lord."
                )
                timelineRow(
                    label: "2001",
                    title: "Leadership Transition",
                    body: "In 2001 Pastor Scott and Carrie Kujath joined the staff and took over as pastors of the church."
                )
                timelineRow(
                    label: "2005",
                    title: "Growth & Expansion",
                    body: "We added much needed kids' classrooms and a youth room in 2005 and have continued to be amazed at how God is using this church family to impact our community for Jesus Christ."
                )
                timelineRow(
                    label: "Today",
                    title: "Looking Forward — PVHA",
                    body: "Pine Valley Heritage Event Center (PVHA) — God has given us a dream of building an indoor event center to (1) bring people closer to Jesus by experiencing God's presence in a non-traditional way, (2) pass the community's western heritage from generation to generation, (3) bless the community through the creation of a local event center, and (4) help fund different ministry projects around the world through hosting events. Currently in fundraising stage; building debt-free."
                )
            }
        }
    }

    // MARK: - What We Believe

    private var whatWeBelieveSection: some View {
        VStack(alignment: .leading, spacing: 14) {
            sectionHeader(icon: "hands.sparkles.fill", title: "What We Believe")

            Text("Aligned with Foursquare doctrine — Jesus Christ as Savior, Baptizer, Healer, and Soon-Coming King.")
                .font(.body)
                .foregroundStyle(.secondary)
                .lineSpacing(3)

            VStack(alignment: .leading, spacing: 10) {
                tenetRow("Jesus Christ is the only Savior — He died for our sins and rose again.")
                tenetRow("Jesus is the Baptizer in the Holy Spirit, empowering believers for life and ministry.")
                tenetRow("Jesus is the Healer — physically, emotionally, and spiritually.")
                tenetRow("Jesus is the Soon-Coming King who will return for His church.")
                tenetRow("The Bible is the inspired, infallible Word of God and our authority for faith and practice.")
                tenetRow("Salvation is a free gift, received by grace through faith in Jesus Christ alone.")
                tenetRow("The Church is the body of Christ, called to make disciples of all nations.")
            }
            .padding(.top, 4)

            VStack(alignment: .leading, spacing: 8) {
                Text("THE FOURSQUARE CHURCH")
                    .font(.caption2)
                    .fontWeight(.semibold)
                    .tracking(1.5)
                    .foregroundStyle(Theme.gold)
                Text("The Foursquare Church (International Church of the Foursquare Gospel) was founded by Aimee Semple McPherson in 1923 in Los Angeles, California, with its origin landmark at Angelus Temple. Aimee developed an extensive social ministry, feeding more than 1.5 million people during the Great Depression. Today there are tens of thousands of Foursquare Churches and meeting places across the globe.")
                    .font(.footnote)
                    .foregroundStyle(.secondary)
                    .lineSpacing(3)
            }
            .padding(14)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(Color(.secondarySystemBackground))
            .clipShape(.rect(cornerRadius: 12))
            .padding(.top, 6)
        }
    }

    // MARK: - Quick Facts

    private var quickFactsSection: some View {
        VStack(alignment: .leading, spacing: 14) {
            sectionHeader(icon: "info.circle.fill", title: "Quick Facts")

            VStack(spacing: 0) {
                factRow(label: "Denomination", value: "Foursquare (International Church of the Foursquare Gospel)")
                Divider()
                factRow(label: "Founded", value: "October 1996")
                Divider()
                factRow(label: "Founders", value: "Pastors Bob and Eleanor Kujath, with about 70 people meeting in the Pine River Valley bank lobby")
                Divider()
                factRow(label: "Current Facility Dedicated", value: "2000")
            }
            .background(Color(.secondarySystemBackground))
            .clipShape(.rect(cornerRadius: 14))
        }
    }

    // MARK: - Building blocks

    private func sectionHeader(icon: String, title: String) -> some View {
        HStack(spacing: 10) {
            Image(systemName: icon)
                .foregroundStyle(Theme.pineLight)
            Text(title)
                .font(.title2.bold())
        }
    }

    private func visionCard(icon: String, title: String, text: String) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(spacing: 10) {
                Image(systemName: icon)
                    .foregroundStyle(Theme.gold)
                Text(title)
                    .font(.headline)
            }
            Text(text)
                .font(.subheadline)
                .foregroundStyle(.secondary)
                .lineSpacing(3)
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 14))
    }

    private func timelineRow(label: String, title: String, body: String) -> some View {
        HStack(alignment: .top, spacing: 14) {
            VStack(spacing: 4) {
                Circle()
                    .fill(Theme.gold)
                    .frame(width: 10, height: 10)
                    .padding(.top, 6)
                Rectangle()
                    .fill(Theme.pineLight.opacity(0.25))
                    .frame(width: 2)
                    .frame(maxHeight: .infinity)
            }
            .frame(width: 10)

            VStack(alignment: .leading, spacing: 6) {
                Text(label.uppercased())
                    .font(.caption)
                    .fontWeight(.semibold)
                    .tracking(1.5)
                    .foregroundStyle(Theme.pineLight)
                Text(title)
                    .font(.headline)
                Text(body)
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
                    .lineSpacing(3)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(14)
            .background(Color(.secondarySystemBackground))
            .clipShape(.rect(cornerRadius: 12))
        }
    }

    private func tenetRow(_ text: String) -> some View {
        HStack(alignment: .top, spacing: 10) {
            Image(systemName: "checkmark.seal.fill")
                .foregroundStyle(Theme.gold)
                .font(.subheadline)
                .padding(.top, 2)
            Text(text)
                .font(.subheadline)
                .foregroundStyle(.primary)
                .lineSpacing(3)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
    }

    private func factRow(label: String, value: String) -> some View {
        HStack(alignment: .top, spacing: 12) {
            Text(label)
                .font(.footnote)
                .fontWeight(.semibold)
                .foregroundStyle(Theme.pineLight)
                .frame(width: 110, alignment: .leading)
            Text(value)
                .font(.footnote)
                .foregroundStyle(.primary)
                .lineSpacing(2)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 12)
    }
}
