#include <bits/stdc++.h>
using namespace std;

int main(){
    int n, s;
    cin >> n >> s;
    vector<int> coin(n);
    for (int &c : coin) cin >> c;

    const int INF = 1000000000;
    vector<int> best(s + 1, INF);
    best[0] = 0;
    for (int x = 1; x <= s; x++)
        for (int c : coin)
            if (c <= x && best[x - c] + 1 < best[x]) best[x] = best[x - c] + 1;
    cout << (best[s] >= INF ? -1 : best[s]) << "\n";
}
