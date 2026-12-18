import Foundation
import SwiftUI

@Observable
class GroupsViewModel {
    var groups: [PCOGroupData] = []
    var isLoading: Bool = false
    var errorMessage: String?
    var hasLoaded: Bool = false

    private let service = PlanningCenterService.shared

    func loadIfNeeded() async {
        if hasLoaded && !groups.isEmpty { return }
        await load()
    }

    func load() async {
        isLoading = true
        errorMessage = nil
        do {
            let fetched = try await service.fetchActiveGroups()
            groups = fetched
            hasLoaded = true
        } catch PlanningCenterError.missingCredentials {
            errorMessage = "Planning Center is not configured. Please contact the administrator."
        } catch PlanningCenterError.httpError(let code, _) {
            if code == 401 {
                errorMessage = "Unable to authenticate with Planning Center. Please check app credentials."
            } else if code == 403 {
                errorMessage = "This Planning Center token doesn't have access to Groups."
            } else {
                errorMessage = "Unable to load groups (error \(code))."
            }
        } catch PlanningCenterError.decodingError {
            errorMessage = "Received unexpected data from Planning Center."
        } catch {
            errorMessage = "Unable to load groups. Please check your connection."
        }
        isLoading = false
    }
}
