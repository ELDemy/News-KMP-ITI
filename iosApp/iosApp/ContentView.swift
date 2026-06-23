import SwiftUI
import SharedLogic

final class HomeObservableModel: ObservableObject {
    @Published var state = HomeState(isLoading: false, articles: [], errorMessage: nil)

    private let viewModel: HomeViewModel
    private var disposable: DisposableHandle?

    init() {
        let apiKey = Bundle.main.object(forInfoDictionaryKey: "NEWS_API_KEY") as? String ?? ""
        NewsKoin.shared.initialize(
            apiKey: apiKey,
            databaseFactory: DatabaseFactory()
        )
        viewModel = NewsKoin.shared.createHomeViewModel()
        disposable = viewModel.watchState { [weak self] newState in
            DispatchQueue.main.async {
                self?.state = newState
            }
        }
    }

    func retry() {
        viewModel.retry()
    }

    func toggleFavorite(_ article: Article) {
        viewModel.toggleFavoriteArticle(article: article)
    }

    deinit {
        disposable?.dispose()
        viewModel.clear()
    }
}

struct ContentView: View {
    @StateObject private var model = HomeObservableModel()

    var body: some View {
        NavigationStack {
            ZStack {
                Color(.systemBackground).ignoresSafeArea()

                ScrollView {
                    LazyVStack(alignment: .leading, spacing: 34) {
                        ForEach(model.state.articles, id: \.id) { article in
                            ArticleRow(article: article) {
                                model.toggleFavorite(article)
                            }
                        }

                        if let error = model.state.errorMessage, model.state.articles.isEmpty {
                            VStack(alignment: .leading, spacing: 8) {
                                Text(error)
                                    .foregroundStyle(.red)
                                Button("Retry") {
                                    model.retry()
                                }
                            }
                        }
                    }
                    .padding(.horizontal, 22)
                    .padding(.top, 22)
                    .padding(.bottom, 28)
                }

                if model.state.isLoading && model.state.articles.isEmpty {
                    ProgressView()
                }
            }
            .navigationTitle("Articles")
            .navigationBarTitleDisplayMode(.large)
        }
    }
}

private struct ArticleRow: View {
    let article: Article
    let onFavoriteTapped: () -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            ArticleImage(urlString: article.imageUrl)
                .aspectRatio(16 / 9, contentMode: .fit)

            HStack(alignment: .top, spacing: 8) {
                Text(article.title)
                    .font(.system(size: 26, weight: .bold))
                    .lineLimit(3)
                    .foregroundStyle(.black)
                    .layoutPriority(1)

                Button(action: onFavoriteTapped) {
                    Image(systemName: article.favorite ? "heart.fill" : "heart")
                        .font(.system(size: 22, weight: .semibold))
                        .foregroundStyle(article.favorite ? Color(red: 0.82, green: 0.20, blue: 0.36) : .secondary)
                        .frame(width: 38, height: 38)
                }
                .buttonStyle(.plain)
                .accessibilityLabel(article.favorite ? "Remove favorite" : "Add favorite")
            }

            if let summary = article.summary, !summary.isEmpty {
                Text(summary)
                    .font(.system(size: 16))
                    .lineSpacing(3)
                    .lineLimit(3)
                    .foregroundStyle(.black)
            }

            Text(String(article.publishedAt.prefix(10)))
                .font(.system(size: 14))
                .foregroundStyle(.secondary)
                .frame(maxWidth: .infinity, alignment: .trailing)
        }
    }
}

private struct ArticleImage: View {
    let urlString: String?

    var body: some View {
        Group {
            if let urlString, let url = URL(string: urlString) {
                AsyncImage(url: url) { phase in
                    switch phase {
                    case .success(let image):
                        image
                            .resizable()
                            .scaledToFill()
                    case .failure:
                        placeholder
                    case .empty:
                        ProgressView()
                    @unknown default:
                        placeholder
                    }
                }
            } else {
                placeholder
            }
        }
        .frame(maxWidth: .infinity)
        .clipped()
        .background(Color(.secondarySystemBackground))
    }

    private var placeholder: some View {
        Rectangle()
            .fill(Color(.secondarySystemBackground))
            .overlay {
                Image(systemName: "newspaper")
                    .font(.system(size: 34))
                    .foregroundStyle(.secondary)
            }
    }
}

struct ContentView_Previews: PreviewProvider {
    static var previews: some View {
        ContentView()
    }
}
