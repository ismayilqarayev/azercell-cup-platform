#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    vector<int> cnt(n + 1, 0);
    for (int i = 0; i < n; i++) {
        int x;
        cin >> x;
        cnt[x]++;
    }

    for (int liars = 0; liars <= n; liars++) {
        if (cnt[liars] == n - liars) {
            cout << n - liars << "\n";
            return 0;
        }
    }
    cout << -1 << "\n";
}
