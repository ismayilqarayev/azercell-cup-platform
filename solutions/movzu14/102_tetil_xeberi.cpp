#include <bits/stdc++.h>
using namespace std;

int main(){
    int n, m, k;
    cin >> n >> m >> k;
    vector<int> dist(n + 1, -1);
    queue<int> q;
    for (int i = 0; i < k; i++) {
        int s;
        cin >> s;
        dist[s] = 0;
        q.push(s);
    }
    vector<vector<int>> adj(n + 1);
    for (int i = 0; i < m; i++) {
        int a, b;
        cin >> a >> b;
        adj[a].push_back(b);
        adj[b].push_back(a);
    }

    int last = 0, reached = 0;
    while (!q.empty()) {
        int v = q.front();
        q.pop();
        reached++;
        last = dist[v];
        for (int u : adj[v])
            if (dist[u] == -1) {
                dist[u] = dist[v] + 1;
                q.push(u);
            }
    }
    cout << (reached == n ? last : -1) << "\n";
}
