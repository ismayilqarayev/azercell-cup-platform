#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    vector<int> h(n);
    stack<int> st;          // indekslər
    long long total = 0;
    for (int i = 0; i < n; i++) {
        cin >> h[i];
        while (!st.empty() && h[st.top()] < h[i]) st.pop();
        if (st.empty()) total += i;
        else total += i - st.top();
        st.push(i);
    }
    cout << total << "\n";
}
