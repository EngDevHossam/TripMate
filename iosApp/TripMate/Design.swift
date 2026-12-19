import SwiftUI
extension Color {
    static let pine = Color(red: 0.08, green: 0.42, blue: 0.36)
    static let mint = Color(red: 0.74, green: 0.88, blue: 0.82)
}
struct Panel<Content: View>: View {
    @ViewBuilder var content: Content
    var body: some View {
        VStack(alignment: .leading, spacing: 12) { content }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(18)
            .background(Color(uiColor: .secondarySystemGroupedBackground), in: RoundedRectangle(cornerRadius: 20))
    }
}
struct PrimaryButton: View {
    let title: String
    let action: () -> Void
    var body: some View {
        Button(action: action) { Text(title).font(.headline).frame(maxWidth: .infinity).padding(8) }
            .buttonStyle(.borderedProminent)
    }
}
struct Page<Content: View>: View {
    @ViewBuilder var content: Content
    var body: some View {
        ScrollView { VStack(alignment: .leading, spacing: 16) { content }.padding(16) }
            .background(Color(uiColor: .systemGroupedBackground))
    }
}
struct Banner: View {
    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            Image(systemName: "airplane.departure").font(.system(size: 42)).foregroundColor(.mint)
            Text("Make room for adventure.").font(.largeTitle.bold())
            Text("Your world, thoughtfully planned.").foregroundColor(.white.opacity(0.8))
        }
        .foregroundColor(.white).frame(maxWidth: .infinity, alignment: .leading).padding(24)
        .background(LinearGradient(colors: [Color(red: 0.06, green: 0.25, blue: 0.24), .pine], startPoint: .topLeading, endPoint: .bottomTrailing), in: RoundedRectangle(cornerRadius: 26))
    }
}
