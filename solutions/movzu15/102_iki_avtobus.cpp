#include <bits/stdc++.h>
using namespace std;

int main(){
    int n, m;
    cin >> n >> m;
    vector<vector<int>> adj(n + 1);
    for (int i = 0; i < m; i++) {
        int a, b;
        cin >> a >> b;
        adj[a].push_back(b);
        adj[b].push_back(a);
    }

    vector<int> color(n + 1, -1);
    int total = 0;
    for (int s = 1; s <= n; s++) {
        if (color[s] != -1) continue;
        int cnt[2] = {0, 0};
        stack<int> st;              // rekursiyasız DFS
        st.push(s);
        color[s] = 0;
        while (!st.empty()) {
            int v = st.top();
            st.pop();
            cnt[color[v]]++;
            for (int u : adj[v]) {
                if (color[u] == -1) {
                    color[u] = 1 - color[v];
                    st.push(u);
                } else if (color[u] == color[v]) {
                    cout << -1 << "\n";
                    return 0;
                }
            }
        }
        total += max(cnt[0], cnt[1]);
    }
    cout << total << "\n";
}
