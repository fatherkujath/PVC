import SwiftUI

struct ContactView: View {
    @State private var showContactForm: Bool = false

    var body: some View {
        ScrollView {
            VStack(spacing: 24) {
                VStack(spacing: 8) {
                    Image(systemName: "envelope.circle.fill")
                        .font(.system(size: 48))
                        .foregroundStyle(Theme.pineLight)
                    Text("Contact Us")
                        .font(.title2.bold())
                    Text("We'd love to hear from you. Reach out anytime!")
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                        .multilineTextAlignment(.center)
                }
                .padding(.top, 8)

                Button {
                    showContactForm = true
                } label: {
                    HStack(spacing: 10) {
                        Image(systemName: "square.and.pencil")
                        Text("Send Us a Message")
                            .font(.subheadline.weight(.semibold))
                    }
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 14)
                    .background(Theme.pineLight)
                    .clipShape(.rect(cornerRadius: 12))
                }
                .padding(.horizontal, 20)

                VStack(spacing: 2) {
                    Link(destination: URL(string: "tel:+19708847196")!) {
                        contactRow(icon: "phone.fill", title: "Phone", value: "(970) 884-7196", color: .green)
                    }
                    Link(destination: URL(string: "mailto:admin@pvc4sq.org")!) {
                        contactRow(icon: "envelope.fill", title: "Email Us", value: "admin@pvc4sq.org", color: .blue)
                    }
                    Link(destination: URL(string: "https://pinevalleychurch.org")!) {
                        contactRow(icon: "globe", title: "Website", value: "pinevalleychurch.org", color: Theme.pineLight)
                    }
                    Link(destination: URL(string: "https://maps.apple.com/?address=1328+County+Rd+501,Bayfield,CO+81122")!) {
                        contactRow(icon: "mappin.and.ellipse", title: "Address", value: "1328 County Rd 501, Bayfield, CO 81122", color: .red)
                    }
                    contactRow(icon: "envelope.fill", title: "Mailing Address", value: "P.O. Box 740, Bayfield, CO 81122", color: .orange)
                }
                .background(Color(.secondarySystemBackground))
                .clipShape(.rect(cornerRadius: 16))
                .padding(.horizontal, 20)

                VStack(alignment: .leading, spacing: 12) {
                    Text("Office Hours")
                        .font(.title3.bold())
                        .padding(.horizontal, 20)

                    VStack(alignment: .leading, spacing: 8) {
                        Label("Monday – Friday", systemImage: "calendar")
                            .font(.subheadline)
                        Label("Please call for current hours", systemImage: "clock.fill")
                            .font(.subheadline)
                            .foregroundStyle(.secondary)
                    }
                    .padding(16)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(Color(.secondarySystemBackground))
                    .clipShape(.rect(cornerRadius: 16))
                    .padding(.horizontal, 20)
                }
            }
            .padding(.bottom, 40)
        }
        .background(Color(.systemBackground))
        .navigationTitle("Get in Touch")
        .sheet(isPresented: $showContactForm) {
            ContactFormSheet()
        }
    }

    private func contactRow(icon: String, title: String, value: String, color: Color) -> some View {
        HStack(spacing: 14) {
            Image(systemName: icon)
                .font(.body)
                .foregroundStyle(color)
                .frame(width: 32, height: 32)
                .background(color.opacity(0.12))
                .clipShape(.rect(cornerRadius: 8))

            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.subheadline.weight(.medium))
                    .foregroundStyle(.primary)
                Text(value)
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }

            Spacer()

            Image(systemName: "chevron.right")
                .font(.caption.weight(.semibold))
                .foregroundStyle(.tertiary)
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 14)
    }
}

struct ContactFormSheet: View {
    @Environment(\.dismiss) private var dismiss
    @State private var name: String = ""
    @State private var email: String = ""
    @State private var phone: String = ""
    @State private var message: String = ""
    @State private var isSubmitting: Bool = false
    @State private var statusMessage: String?
    @State private var didSucceed: Bool = false

    private var canSubmit: Bool {
        !name.trimmingCharacters(in: .whitespaces).isEmpty
            && !email.trimmingCharacters(in: .whitespaces).isEmpty
            && !message.trimmingCharacters(in: .whitespaces).isEmpty
            && !isSubmitting
    }

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    TextField("Your Name", text: $name)
                        .textContentType(.name)
                    TextField("Email", text: $email)
                        .textContentType(.emailAddress)
                        .keyboardType(.emailAddress)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                    TextField("Phone (optional)", text: $phone)
                        .textContentType(.telephoneNumber)
                        .keyboardType(.phonePad)
                }

                Section("Your Message") {
                    TextEditor(text: $message)
                        .frame(minHeight: 140)
                }

                if let statusMessage {
                    Section {
                        Text(statusMessage)
                            .font(.subheadline)
                            .foregroundStyle(didSucceed ? Color.green : Color.red)
                    }
                }
            }
            .navigationTitle("Contact Us")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    if isSubmitting {
                        ProgressView()
                    } else {
                        Button("Send") {
                            Task { await submit() }
                        }
                        .disabled(!canSubmit)
                        .fontWeight(.semibold)
                    }
                }
            }
            .disabled(didSucceed)
        }
    }

    private func submit() async {
        isSubmitting = true
        statusMessage = nil
        let payload = FormSubmissionService.Payload(
            name: name.trimmingCharacters(in: .whitespaces),
            email: email.trimmingCharacters(in: .whitespaces),
            phone: phone.trimmingCharacters(in: .whitespaces).isEmpty ? nil : phone.trimmingCharacters(in: .whitespaces),
            message: message.trimmingCharacters(in: .whitespaces)
        )
        do {
            try await FormSubmissionService.submit(kind: .contact, payload: payload)
            didSucceed = true
            statusMessage = "Thanks! Your message has been sent."
            isSubmitting = false
            try? await Task.sleep(for: .seconds(1.5))
            dismiss()
        } catch {
            isSubmitting = false
            statusMessage = "Something went wrong. Please try again."
        }
    }
}
