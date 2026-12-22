#include <bits/stdc++.h>
using namespace std;

int main(){
    int n, m;
    cin >> n >> m;
    vector<string> g(n);
    for (string &row : g) cin >> row;

    int dr[] = {1, -1, 0, 0}, dc[] = {0, 0, 1, -1};
    int lakes = 0;
    for (int i = 0; i < n; i++)
        for (int j = 0; j < m; j++) {
            if (g[i][j] != '~') continue;
            bool sea = false;
            stack<pair<int,int>> st;    // rekursiyasız DFS
            st.push({i, j});
            g[i][j] = '#';
            while (!st.empty()) {
                int r = st.top().first, c = st.top().second;
                st.pop();
                if (r == 0 || c == 0 || r == n - 1 || c == m - 1) sea = true;
                for (int k = 0; k < 4; k++) {
                    int x = r + dr[k], y = c + dc[k];
                    if (x < 0 || y < 0 || x >= n || y >= m || g[x][y] != '~') continue;
                    g[x][y] = '#';
                    st.push({x, y});
                }
            }
            if (!sea) lakes++;
        }
    cout << lakes << "\n";
}
