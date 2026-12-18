import SwiftUI

/// The two variants of the Prayer & Praise form. Both share one form UI;
/// every string difference lives in `copy`.
nonisolated enum PrayerFormKind: String, Identifiable, CaseIterable {
    case prayerRequest = "prayer_request"
    case praiseReport = "praise_report"

    var id: String { rawValue }

    var copy: PrayerFormCopy {
        switch self {
        case .prayerRequest:
            return PrayerFormCopy(
                icon: "hands.sparkles.fill",
                chooserTitle: "Prayer Request",
                chooserSubtitle: "Share what's on your heart",
                eyebrow: "We're Here For You",
                title: "Prayer Request",
                subtitle: "Share what's on your heart — we'd be honored to pray with you.",
                shareQuestion: "Who would you like us to share your prayer request with?",
                messageLabel: "How can we be praying for you?",
                placeholder: "Share your prayer request...",
                submitTitle: "Submit Prayer Request",
                successTitle: "Prayer request received",
                successMessage: "Our team is praying for you.",
                errorTitle: "Couldn't send your request",
                errorMessage: "Please try again in a moment."
            )
        case .praiseReport:
            return PrayerFormCopy(
                icon: "sparkles",
                chooserTitle: "Praise Report",
                chooserSubtitle: "Share what God has done",
                eyebrow: "We Celebrate With You",
                title: "Praise Report",
                subtitle: "Share what God has done — we'd be honored to celebrate with you.",
                shareQuestion: "Who would you like us to share your praise report with?",
                messageLabel: "What would you like to praise God for?",
                placeholder: "Share your praise report...",
                submitTitle: "Submit Praise Report",
                successTitle: "Praise report received",
                successMessage: "Thank you for sharing — we're rejoicing with you.",
                errorTitle: "Couldn't send your praise report",
                errorMessage: "Please try again in a moment."
            )
        }
    }
}

nonisolated struct PrayerFormCopy {
    let icon: String
    let chooserTitle: String
    let chooserSubtitle: String
    let eyebrow: String
    let title: String
    let subtitle: String
    let shareQuestion: String
    let messageLabel: String
    let placeholder: String
    let submitTitle: String
    let successTitle: String
    let successMessage: String
    let errorTitle: String
    let errorMessage: String
}

nonisolated enum PrayerShareOption: String, CaseIterable, Identifiable {
    case staff
    case prayerTeam = "prayer_team"

    var id: String { rawValue }

    var label: String {
        switch self {
        case .staff: return "Staff only"
        case .prayerTeam: return "Prayer team"
        }
    }
}

// MARK: - Chooser

struct PrayerPraiseChooserSheet: View {
    let onSelect: (PrayerFormKind) -> Void
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        VStack(spacing: 18) {
            Capsule()
                .fill(Color.secondary.opacity(0.3))
                .frame(width: 38, height: 5)
                .padding(.top, 10)

            VStack(spacing: 6) {
                Text("How can we come alongside you?")
                    .font(.system(.title3, design: .serif, weight: .bold))
                    .multilineTextAlignment(.center)
                Text("Choose what you'd like to share")
                    .font(.footnote)
                    .foregroundStyle(.secondary)
            }
            .padding(.horizontal, 24)

            VStack(spacing: 12) {
                ForEach(PrayerFormKind.allCases) { kind in
                    Button {
                        onSelect(kind)
                    } label: {
                        chooserRow(kind)
                    }
                    .buttonStyle(PressableScaleStyle())
                }
            }
            .padding(.horizontal, 20)

            Button("Not now") { dismiss() }
                .font(.subheadline)
                .foregroundStyle(.secondary)
                .padding(.top, 2)

            Spacer(minLength: 0)
        }
        .padding(.bottom, 16)
    }

    private func chooserRow(_ kind: PrayerFormKind) -> some View {
        let copy = kind.copy
        return HStack(spacing: 14) {
            Image(systemName: copy.icon)
                .font(.system(size: 20, weight: .semibold))
                .foregroundStyle(Theme.pineLight)
                .frame(width: 48, height: 48)
                .background(Theme.pineLight.opacity(0.12), in: Circle())

            VStack(alignment: .leading, spacing: 3) {
                Text(copy.chooserTitle)
                    .font(.headline)
                    .foregroundStyle(.primary)
                Text(copy.chooserSubtitle)
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
            }

            Spacer(minLength: 8)

            Image(systemName: "chevron.right")
                .font(.footnote.weight(.semibold))
                .foregroundStyle(.tertiary)
        }
        .padding(16)
        .frame(maxWidth: .infinity)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 18))
    }
}

private struct PressableScaleStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.97 : 1)
            .animation(.spring(response: 0.28, dampingFraction: 0.7), value: configuration.isPressed)
    }
}

// MARK: - Form

struct PrayerPraiseFormView: View {
    let kind: PrayerFormKind

    @Environment(\.dismiss) private var dismiss

    @State private var firstName: String = ""
    @State private var lastName: String = ""
    @State private var email: String = ""
    @State private var selectedShare: Set<PrayerShareOption> = []
    @State private var message: String = ""
    @State private var isSubmitting: Bool = false
    @State private var showValidation: Bool = false
    @State private var toast: FormToast?

    private static let maxName = 80
    private static let maxEmail = 255
    private static let maxMessage = 4000

    private var copy: PrayerFormCopy { kind.copy }

    private var isEmailValid: Bool {
        let trimmed = email.trimmingCharacters(in: .whitespaces)
        guard !trimmed.isEmpty else { return false }
        return trimmed.range(of: #"^[^\s@]+@[^\s@]+\.[^\s@]+$"#, options: .regularExpression) != nil
    }

    private var isValid: Bool {
        !firstName.trimmingCharacters(in: .whitespaces).isEmpty
            && !lastName.trimmingCharacters(in: .whitespaces).isEmpty
            && isEmailValid
            && !selectedShare.isEmpty
            && !message.trimmingCharacters(in: .whitespaces).isEmpty
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 18) {
                    header
                    nameCard
                    shareCard
                    messageCard
                    submitButton
                }
                .padding(.horizontal, 20)
                .padding(.bottom, 40)
            }
            .scrollDismissesKeyboard(.interactively)
            .background(Color(.systemGroupedBackground))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
            }
            .overlay(alignment: .top) {
                if let toast {
                    ToastBanner(toast: toast)
                        .padding(.horizontal, 16)
                        .padding(.top, 8)
                        .transition(.move(edge: .top).combined(with: .opacity))
                }
            }
            .animation(.spring(response: 0.4, dampingFraction: 0.8), value: toast)
        }
    }

    // MARK: Sections

    private var header: some View {
        VStack(spacing: 10) {
            Image(systemName: copy.icon)
                .font(.system(size: 24, weight: .semibold))
                .foregroundStyle(Theme.pineLight)
                .frame(width: 58, height: 58)
                .background(Theme.pineLight.opacity(0.12), in: Circle())

            Text(copy.eyebrow.uppercased())
                .font(.caption2.weight(.bold))
                .tracking(1.6)
                .foregroundStyle(Theme.pineLight)

            Text(copy.title)
                .font(.system(.title, design: .serif, weight: .bold))
                .multilineTextAlignment(.center)

            Text(copy.subtitle)
                .font(.subheadline)
                .foregroundStyle(.secondary)
                .multilineTextAlignment(.center)
        }
        .frame(maxWidth: .infinity)
        .padding(.top, 8)
        .padding(.bottom, 2)
    }

    private var nameCard: some View {
        FormCard {
            VStack(spacing: 14) {
                LabeledField(
                    label: "First name",
                    text: $firstName,
                    placeholder: "First name",
                    limit: Self.maxName,
                    contentType: .givenName,
                    showError: showValidation && firstName.trimmingCharacters(in: .whitespaces).isEmpty,
                    errorText: "Required"
                )
                Divider()
                LabeledField(
                    label: "Last name",
                    text: $lastName,
                    placeholder: "Last name",
                    limit: Self.maxName,
                    contentType: .familyName,
                    showError: showValidation && lastName.trimmingCharacters(in: .whitespaces).isEmpty,
                    errorText: "Required"
                )
                Divider()
                LabeledField(
                    label: "Email",
                    text: $email,
                    placeholder: "you@example.com",
                    limit: Self.maxEmail,
                    contentType: .emailAddress,
                    keyboard: .emailAddress,
                    showError: showValidation && !isEmailValid,
                    errorText: email.trimmingCharacters(in: .whitespaces).isEmpty ? "Required" : "Enter a valid email"
                )
            }
        }
    }

    private var shareCard: some View {
        FormCard {
            VStack(alignment: .leading, spacing: 12) {
                Text(copy.shareQuestion)
                    .font(.subheadline.weight(.semibold))

                ForEach(PrayerShareOption.allCases) { option in
                    Button {
                        toggle(option)
                    } label: {
                        HStack(spacing: 12) {
                            Image(systemName: selectedShare.contains(option) ? "checkmark.square.fill" : "square")
                                .font(.system(size: 20))
                                .foregroundStyle(selectedShare.contains(option) ? Theme.pineLight : Color.secondary)
                            Text(option.label)
                                .font(.subheadline)
                                .foregroundStyle(.primary)
                            Spacer()
                        }
                        .contentShape(Rectangle())
                    }
                    .buttonStyle(.plain)
                }

                if showValidation && selectedShare.isEmpty {
                    Text("Please choose at least one.")
                        .font(.caption)
                        .foregroundStyle(.red)
                }
            }
        }
    }

    private var messageCard: some View {
        FormCard {
            VStack(alignment: .leading, spacing: 8) {
                Text(copy.messageLabel)
                    .font(.subheadline.weight(.semibold))

                ZStack(alignment: .topLeading) {
                    if message.isEmpty {
                        Text(copy.placeholder)
                            .font(.subheadline)
                            .foregroundStyle(.tertiary)
                            .padding(.top, 8)
                            .padding(.leading, 5)
                            .allowsHitTesting(false)
                    }
                    TextEditor(text: $message)
                        .font(.subheadline)
                        .scrollContentBackground(.hidden)
                        .frame(minHeight: 170)
                        .onChange(of: message) { _, newValue in
                            if newValue.count > Self.maxMessage {
                                message = String(newValue.prefix(Self.maxMessage))
                            }
                        }
                }

                HStack {
                    if showValidation && message.trimmingCharacters(in: .whitespaces).isEmpty {
                        Text("Required")
                            .font(.caption)
                            .foregroundStyle(.red)
                    }
                    Spacer()
                    Text("\(message.count)/\(Self.maxMessage)")
                        .font(.caption2)
                        .foregroundStyle(.tertiary)
                }
            }
        }
    }

    private var submitButton: some View {
        Button {
            Task { await submit() }
        } label: {
            HStack(spacing: 10) {
                if isSubmitting {
                    ProgressView()
                        .tint(.white)
                }
                Text(isSubmitting ? "Sending…" : copy.submitTitle)
                    .font(.headline)
            }
            .foregroundStyle(.white)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 16)
            .background(Theme.pineLight.opacity(isSubmitting ? 0.7 : 1))
            .clipShape(.rect(cornerRadius: 16))
        }
        .buttonStyle(PressableScaleStyle())
        .disabled(isSubmitting)
        .padding(.top, 4)
        .sensoryFeedback(.success, trigger: toast?.isSuccess == true)
    }

    // MARK: Actions

    private func toggle(_ option: PrayerShareOption) {
        if selectedShare.contains(option) {
            selectedShare.remove(option)
        } else {
            selectedShare.insert(option)
        }
    }

    private func submit() async {
        guard !isSubmitting else { return }
        guard isValid else {
            showValidation = true
            return
        }
        showValidation = false
        isSubmitting = true
        toast = nil

        let payload = FormSubmissionService.PrayerPayload(
            firstName: firstName.trimmingCharacters(in: .whitespaces),
            lastName: lastName.trimmingCharacters(in: .whitespaces),
            email: email.trimmingCharacters(in: .whitespaces),
            shareWith: PrayerShareOption.allCases
                .filter { selectedShare.contains($0) }
                .map(\.rawValue),
            request: message.trimmingCharacters(in: .whitespacesAndNewlines),
            kind: kind.rawValue
        )

        do {
            try await FormSubmissionService.submitPrayer(payload)
            isSubmitting = false
            toast = FormToast(title: copy.successTitle, message: copy.successMessage, isSuccess: true)
            resetForm()
            try? await Task.sleep(for: .seconds(1.6))
            dismiss()
        } catch {
            isSubmitting = false
            toast = FormToast(title: copy.errorTitle, message: copy.errorMessage, isSuccess: false)
            try? await Task.sleep(for: .seconds(3))
            if toast?.isSuccess == false { toast = nil }
        }
    }

    private func resetForm() {
        firstName = ""
        lastName = ""
        email = ""
        message = ""
        selectedShare = []
    }
}

// MARK: - Building blocks

private struct FormCard<Content: View>: View {
    @ViewBuilder var content: Content

    var body: some View {
        content
            .padding(18)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(Color(.secondarySystemGroupedBackground))
            .clipShape(.rect(cornerRadius: 18))
    }
}

private struct LabeledField: View {
    let label: String
    @Binding var text: String
    let placeholder: String
    let limit: Int
    var contentType: UITextContentType?
    var keyboard: UIKeyboardType = .default
    let showError: Bool
    let errorText: String

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            HStack(spacing: 6) {
                Text(label)
                    .font(.caption.weight(.semibold))
                    .foregroundStyle(.secondary)
                if showError {
                    Text(errorText)
                        .font(.caption2.weight(.medium))
                        .foregroundStyle(.red)
                }
                Spacer()
            }
            TextField(placeholder, text: $text)
                .font(.body)
                .textContentType(contentType)
                .keyboardType(keyboard)
                .textInputAutocapitalization(keyboard == .emailAddress ? .never : .words)
                .autocorrectionDisabled(keyboard == .emailAddress)
                .onChange(of: text) { _, newValue in
                    if newValue.count > limit {
                        text = String(newValue.prefix(limit))
                    }
                }
        }
    }
}

nonisolated struct FormToast: Equatable {
    let title: String
    let message: String
    let isSuccess: Bool
}

private struct ToastBanner: View {
    let toast: FormToast

    var body: some View {
        HStack(spacing: 12) {
            Image(systemName: toast.isSuccess ? "checkmark.circle.fill" : "exclamationmark.triangle.fill")
                .font(.system(size: 20, weight: .semibold))
                .foregroundStyle(toast.isSuccess ? Theme.pineLight : Color.red)

            VStack(alignment: .leading, spacing: 2) {
                Text(toast.title)
                    .font(.subheadline.weight(.semibold))
                Text(toast.message)
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
            Spacer(minLength: 0)
        }
        .padding(14)
        .background(.regularMaterial)
        .clipShape(.rect(cornerRadius: 16))
        .shadow(color: .black.opacity(0.14), radius: 14, y: 6)
    }
}

// MARK: - Presentation flow

/// Presents the chooser, then the matching form once the chooser closes.
private struct PrayerPraiseFlowModifier: ViewModifier {
    @Binding var isPresented: Bool
    @State private var pendingKind: PrayerFormKind?
    @State private var activeKind: PrayerFormKind?

    func body(content: Content) -> some View {
        content
            .sheet(isPresented: $isPresented, onDismiss: {
                if let pendingKind {
                    activeKind = pendingKind
                    self.pendingKind = nil
                }
            }) {
                PrayerPraiseChooserSheet { kind in
                    pendingKind = kind
                    isPresented = false
                }
                .presentationDetents([.height(380)])
                .presentationDragIndicator(.hidden)
            }
            .sheet(item: $activeKind) { kind in
                PrayerPraiseFormView(kind: kind)
            }
    }
}

extension View {
    /// Attaches the "Prayer & Praise" chooser + form flow to a view.
    func prayerPraiseFlow(isPresented: Binding<Bool>) -> some View {
        modifier(PrayerPraiseFlowModifier(isPresented: isPresented))
    }
}
