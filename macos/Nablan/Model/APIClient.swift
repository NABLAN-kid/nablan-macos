import Foundation

enum APIError: LocalizedError {
    case transport(String)
    case server(String)
    case undecodable

    var errorDescription: String? {
        switch self {
        case .transport(let message): message
        case .server(let message): message
        case .undecodable: "官网返回了无法读取的内容。"
        }
    }
}

struct AccountUser: Decodable, Equatable {
    var id: String
    var email: String

    init(id: String, email: String) {
        self.id = id
        self.email = email
    }

    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        email = try container.decode(String.self, forKey: .email)
        if let text = try? container.decode(String.self, forKey: .id) {
            id = text
        } else if let number = try? container.decode(Int.self, forKey: .id) {
            id = String(number)
        } else {
            id = ""
        }
    }

    private enum CodingKeys: String, CodingKey { case id, email }
}

struct AuthResult: Decodable {
    var user: AccountUser?
    var verificationRequired: Bool?
    var challenge: String?
    var resendAfter: Int?
    var email: String?
    var passwordResetRequired: Bool?
    var resetToken: String?
    var signInRequired: Bool?
}

struct MeResponse: Decodable {
    var user: AccountUser?
}

struct CocreationState: Decodable, Equatable {
    var userId: String?
    var owner: Bool
    var ownerConfigured: Bool
    var status: String
    var agreementVersion: String?
    var application: Application?

    struct Application: Decodable, Equatable {
        var status: String?
        var reason: String?
        var reviewNote: String?
    }

    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let number = try? container.decode(Int.self, forKey: .userId) {
            userId = String(number)
        } else if let text = try? container.decode(String.self, forKey: .userId) {
            userId = text
        } else {
            userId = nil
        }
        owner = try container.decodeIfPresent(Bool.self, forKey: .owner) ?? false
        ownerConfigured = try container.decodeIfPresent(Bool.self, forKey: .ownerConfigured) ?? false
        status = try container.decodeIfPresent(String.self, forKey: .status) ?? "guest"
        agreementVersion = try container.decodeIfPresent(String.self, forKey: .agreementVersion)
        application = try container.decodeIfPresent(Application.self, forKey: .application)
    }

    private enum CodingKeys: String, CodingKey {
        case userId, owner, ownerConfigured, status, agreementVersion, application
    }

    var statusLine: String {
        if ownerConfigured == false { return "站主审核尚未配置，暂不能提交申请。" }
        switch status {
        case "guest": return "请先登录官网账号，再申请加入共创。"
        case "none": return "尚未申请。开发工具与虚拟公司已锁定。"
        case "pending": return "申请待审核。开发工具与虚拟公司已锁定。"
        case "approved": return "已加入共创。开发工具与虚拟公司已开放。"
        case "rejected": return "申请未获批准或资格已撤销，可以重新申请。"
        default: return status
        }
    }

    var toolsUnlocked: Bool { status == "approved" }
}

struct CompanyNews: Decodable, Equatable {
    struct Item: Decodable, Equatable {
        var id: Int
        var title: String
        var text: String
        var version: Int
        var published_at: Double
    }
    var published: Item?
}

struct FeaturedWork: Decodable, Equatable {
    struct Work: Decodable, Equatable {
        var id: Int
        var title: String
        var text: String
        var createdAt: Double
        var imageUrl: String

        var absoluteImageURL: URL? {
            URL(string: imageUrl, relativeTo: SiteCatalog.origin)?.absoluteURL
        }
    }
    var work: Work?
}

struct Letter: Decodable, Identifiable, Equatable {
    var id: Int
    var title: String
    var body: String
    var created: Double
    var unread: Bool?
    var user_id: Int?

    var createdDate: Date { Date(timeIntervalSince1970: created / 1000) }
}

struct MailboxBox: Decodable, Equatable {
    var accountId: String?
    var owner: Bool
    var inbox: [Letter]
    var sent: [Letter]
    var received: [Letter]?

    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let text = try? container.decode(String.self, forKey: .accountId) {
            accountId = text
        } else if let number = try? container.decode(Int.self, forKey: .accountId) {
            accountId = String(number)
        } else {
            accountId = nil
        }
        owner = try container.decodeIfPresent(Bool.self, forKey: .owner) ?? false
        inbox = try container.decodeIfPresent([Letter].self, forKey: .inbox) ?? []
        sent = try container.decodeIfPresent([Letter].self, forKey: .sent) ?? []
        received = try container.decodeIfPresent([Letter].self, forKey: .received)
    }

    private enum CodingKeys: String, CodingKey {
        case accountId, owner, inbox, sent, received
    }
}

struct UnreadStatus: Decodable {
    var unread: Int?
}

/// 官网现有 JSON 接口。会话 Cookie 由系统存储，登录后随请求带上。
struct APIClient {
    static let shared = APIClient()

    private let session: URLSession = {
        let configuration = URLSessionConfiguration.default
        configuration.httpCookieAcceptPolicy = .always
        configuration.httpShouldSetCookies = true
        configuration.httpCookieStorage = HTTPCookieStorage.shared
        configuration.timeoutIntervalForRequest = 25
        configuration.requestCachePolicy = .reloadIgnoringLocalCacheData
        return URLSession(configuration: configuration)
    }()

    func get<T: Decodable>(_ path: String) async throws -> T {
        try await send(path, method: "GET", body: nil)
    }

    func post<T: Decodable>(_ path: String, body: [String: Any]) async throws -> T {
        try await send(path, method: "POST", body: body)
    }

    private func send<T: Decodable>(_ path: String, method: String, body: [String: Any]?) async throws -> T {
        let suffix = path.hasPrefix("/") ? path : "/" + path
        guard let url = URL(string: "https://www.thyself.org.cn" + suffix) else {
            throw APIError.transport("地址无效")
        }
        var request = URLRequest(url: url)
        request.httpMethod = method
        request.setValue("application/json", forHTTPHeaderField: "Accept")
        request.setValue("https://www.thyself.org.cn", forHTTPHeaderField: "Origin")
        request.setValue("https://www.thyself.org.cn/", forHTTPHeaderField: "Referer")
        if let body {
            request.setValue("application/json", forHTTPHeaderField: "Content-Type")
            request.httpBody = try JSONSerialization.data(withJSONObject: body)
        }
        let data: Data
        let response: URLResponse
        do {
            (data, response) = try await session.data(for: request)
        } catch {
            throw APIError.transport(error.localizedDescription)
        }
        let status = (response as? HTTPURLResponse)?.statusCode ?? 0
        if !(200..<300).contains(status) {
            let message = (try? JSONDecoder().decode(ErrorBody.self, from: data))?.error
            throw APIError.server(message ?? "官网返回 \(status)")
        }
        do {
            return try JSONDecoder().decode(T.self, from: data)
        } catch {
            throw APIError.undecodable
        }
    }
}

private struct ErrorBody: Decodable {
    var error: String?
}

struct DiscardBody: Decodable {}
