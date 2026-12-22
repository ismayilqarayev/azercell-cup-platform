#include <bits/stdc++.h>
using namespace std;

int main(){
    int n, r1, c1, r2, c2;
    cin >> n >> r1 >> c1 >> r2 >> c2;
    int dr[] = {1, 1, -1, -1, 2, 2, -2, -2};
    int dc[] = {2, -2, 2, -2, 1, -1, 1, -1};

    vector<vector<int>> dist(n + 1, vector<int>(n + 1, -1));
    queue<pair<int,int>> q;
    dist[r1][c1] = 0;
    q.push({r1, c1});
    while (!q.empty()) {
        int r = q.front().first, c = q.front().second;
        q.pop();
        for (int k = 0; k < 8; k++) {
            int x = r + dr[k], y = c + dc[k];
            if (x < 1 || y < 1 || x > n || y > n || dist[x][y] != -1) continue;
            dist[x][y] = dist[r][c] + 1;
            q.push({x, y});
        }
    }
    cout << dist[r2][c2] << "\n";
}
