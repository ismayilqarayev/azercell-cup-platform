#include <bits/stdc++.h>
using namespace std;

int main(){
    int A, B, C;
    cin >> A >> B >> C;
    vector<vector<int>> dist(A + 1, vector<int>(B + 1, -1));
    queue<pair<int,int>> q;
    dist[0][0] = 0;
    q.push({0, 0});
    while (!q.empty()) {
        int x = q.front().first, y = q.front().second;
        q.pop();
        if (x == C || y == C) { cout << dist[x][y] << "\n"; return 0; }
        int toB = min(x, B - y), toA = min(y, A - x);
        vector<pair<int,int>> next = {
            {A, y}, {x, B}, {0, y}, {x, 0}, {x - toB, y + toB}, {x + toA, y - toA}
        };
        for (auto s : next)
            if (dist[s.first][s.second] == -1) {
                dist[s.first][s.second] = dist[x][y] + 1;
                q.push(s);
            }
    }
    cout << -1 << "\n";
}
