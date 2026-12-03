import SwiftUI

struct OverviewScreen: View {
    @Environment(ConsoleStore.self) private var store

    var body: some View {
        VStack(alignment: .leading, spacing: 28) {
            HStack(alignment: .center, spacing: 22) {
                Image("Mark")
                    .resizable()
                    .interpolation(.high)
                    .frame(width: 88, height: 88)
                VStack(alignment: .leading, spacing: 6) {
                    Text("NABLAN")
                        .font(.system(size: 12, weight: .semibold))
                        .tracking(2)
                        .foregroundStyle(Paper.muted)
                    Text("纳布兰")
                        .font(Paper.serif(48))
                        .foregroundStyle(Paper.ink)
                    Text("探索数字世界与真实生活的连接。")
                        .font(.system(size: 16))
                        .foregroundStyle(Paper.ink)
                }
            }

            Text("网站全生态控制台。账号、邮筒、共创、新闻和展厅读取 www.thyself.org.cn 的现有接口。没有单独的账号库，也不把官网页面嵌进窗口。")
                .font(.system(size: 15))
                .foregroundStyle(Paper.muted)
                .frame(maxWidth: 640, alignment: .leading)

            HStack(alignment: .top, spacing: 16) {
                newsCard
                artCard
            }

            VStack(alignment: .leading, spacing: 10) {
                Text("模块")
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundStyle(Paper.muted)
                LazyVGrid(columns: [GridItem(.adaptive(minimum: 140), spacing: 8)], alignment: .leading, spacing: 8) {
                    ForEach(ConsoleSection.allCases.filter { $0 != .overview }) { section in
                        Button(section.title) { store.open(section) }
                            .buttonStyle(.plain)
                            .font(.system(size: 14, weight: .medium))
                            .frame(maxWidth: .infinity, minHeight: 40, alignment: .leading)
                            .padding(.horizontal, 12)
                            .background(Color.white)
                            .overlay(Rectangle().strokeBorder(Paper.line, lineWidth: 1))
                    }
                }
            }
        }
    }

    private var newsCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("官网新闻")
                .font(.system(size: 12, weight: .semibold))
                .tracking(1.2)
                .foregroundStyle(Paper.muted)
            if let news = store.news {
                Text(news.title)
                    .font(Paper.serif(26))
                    .foregroundStyle(Paper.ink)
                Text(Date(timeIntervalSince1970: news.published_at / 1000).nablanStamp)
                    .font(.system(size: 12))
                    .foregroundStyle(Paper.muted)
                Text(news.text)
                    .font(.system(size: 15))
                    .foregroundStyle(Paper.ink)
                    .lineSpacing(4)
                    .fixedSize(horizontal: false, vertical: true)
            } else {
                Text("正在读取 /api/cocreation/company/news")
                    .font(.system(size: 14))
                    .foregroundStyle(Paper.muted)
            }
        }
        .padding(22)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color.white)
        .overlay(Rectangle().strokeBorder(Paper.line, lineWidth: 1))
    }

    private var artCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("首页展品")
                .font(.system(size: 12, weight: .semibold))
                .tracking(1.2)
                .foregroundStyle(Paper.muted)
            if let work = store.featured {
                if let url = work.absoluteImageURL {
                    AsyncImage(url: url) { phase in
                        switch phase {
                        case .success(let image):
                            image.resizable().scaledToFit().frame(maxHeight: 180)
                        default:
                            Rectangle().fill(Paper.sheet).frame(height: 120)
                        }
                    }
                }
                Text(work.title)
                    .font(Paper.serif(26))
                Text(work.text)
                    .font(.system(size: 15))
                    .foregroundStyle(Paper.ink)
            } else {
                Text("展厅当前没有公开的首页展品。")
                    .font(.system(size: 14))
                    .foregroundStyle(Paper.muted)
            }
        }
        .padding(22)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color.white)
        .overlay(Rectangle().strokeBorder(Paper.line, lineWidth: 1))
    }
}
