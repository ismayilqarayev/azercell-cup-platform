-- Hər mövzuya 3 hekayəli məsələ (teq: hekayə). Mövcud bazada SeedLoader dolu mövzulara toxunmur, ona görə bir dəfə buradan yazılır.
-- Problemi olmayan mövzu (yeni baza) ötürülür: onu SeedLoader seed-data.json-dan tam doldurur. Eyni məzmunu tools/story-problems.test.js yoxlayır.

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), 'Əsas Məsələlər', 'Güzgüdəki saat', 'MID',
'Aysel bərbərdə oturub və divardakı əqrəbli saatı yalnız güzgüdə görür. Saatın üzərində rəqəmlər yoxdur, ona görə güzgüdəki görüntü adi saat kimi görünür, amma göstərdiyi vaxt yanlışdır.

Aysel güzgüdə H saat M dəqiqə görür. Əslində saat neçədir?',
'Bir sətirdə iki tam ədəd: güzgüdə görünən saat H (1 ≤ H ≤ 12) və dəqiqə M (0 ≤ M ≤ 59).',
'Həqiqi vaxtın saatı (1-dən 12-yə qədər) və dəqiqəsi, ara boşluğu ilə.',
'3 0',
'9 0',
'Güzgü saatı 12-lik oxuna görə çevirir: görünən vaxtla həqiqi vaxtın cəmi tam 12 saat (720 dəqiqə) edir. Vaxtı dəqiqəyə çevirib 720-dən çıxın, 0 saatını isə 12 kimi yazın.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    int h, m;
    cin >> h >> m;

    int seen = (h % 12) * 60 + m;
    int real = (720 - seen) % 720;

    int hour = real / 60;
    if (hour == 0) hour = 12;
    cout << hour << " " << real % 60 << "\n";
}'
    FROM topic t WHERE t.slug = 'week1' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('şərt'), ('%')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), 'Əsas Məsələlər', 'Şam ustası', 'MID',
'Qış axşamlarında işıq kəsilir və Kərim baba hər axşam bir şam yandırır. Şam yanıb qurtaranda ondan bir qalıq qalır. Baba qənaətcildir: K qalığı əridib bir yeni şam düzəldir. Yeni şam da yananda qalıq verir.

Babanın əvvəldə N şamı var. O, evi ən çoxu neçə axşam işıqlandıra bilər?',
'Bir sətirdə iki tam ədəd: şamların sayı N (1 ≤ N ≤ 10^9) və bir yeni şam üçün lazım olan qalıqların sayı K (2 ≤ K ≤ 100).',
'Evin işıqlı olacağı axşamların ən böyük sayı.',
'10 3',
'14',
'Prosesi olduğu kimi təqlid edin: qalıqlardan neçə yeni şam çıxır (qalıq / K) və neçə qalıq artıq qalır (qalıq % K). Yeni yananların qalıqlarını da əlavə etməyi unutmayın. Dövr qalıqların sayı K-dan az olana qədər davam edir.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    long long n, k;
    cin >> n >> k;

    long long evenings = n;
    long long stubs = n;
    while (stubs >= k) {
        long long fresh = stubs / k;
        evenings += fresh;
        stubs = stubs % k + fresh;
    }
    cout << evenings << "\n";
}'
    FROM topic t WHERE t.slug = 'week1' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('while'), ('%')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), 'Əsas Məsələlər', 'Quyudakı ilbiz', 'MID',
'Balaca ilbiz dərinliyi H metr olan quyunun dibinə düşüb. Gündüz A metr yuxarı dırmaşır, gecə yatanda isə B metr geri sürüşür. Quyunun ağzına çatan kimi çölə çıxır və bir daha geri düşmür.

İlbiz neçənci gün quyudan çıxacaq?',
'Bir sətirdə üç tam ədəd H, A və B (1 ≤ H ≤ 10^15, 0 ≤ B < A ≤ 10^9).',
'İlbizin quyudan çıxdığı günün nömrəsi (birinci gün 1-dir).',
'10 3 2',
'8',
'Son gün xüsusidir: həmin gün geri sürüşmə yoxdur. Ona görə əvvəl H − A metri gündə A − B sürəti ilə keçmək, sonra bir gün də əlavə etmək lazımdır. H 10^15 ola bildiyi üçün günləri bir-bir saymaq çox yavaşdır.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    long long h, a, b;
    cin >> h >> a >> b;

    if (h <= a) {
        cout << 1 << "\n";
    } else {
        long long rest = h - a;
        long long speed = a - b;
        cout << (rest + speed - 1) / speed + 1 << "\n";
    }
}'
    FROM topic t WHERE t.slug = 'week1' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('riyaziyyat'), ('şərt')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Günəş görməyən evlər', 'MID',
'Küçədə qərbdən şərqə bir sırada N bina var. Səhər üfüqi günəş şüaları şərqdən, axşam isə qərbdən gəlir. Binanın damındakı bağa şüa yalnız o halda düşür ki, günəş tərəfdə ondan hündür və ya onunla eyni hündürlükdə bina olmasın.

Bəzi bağlar nə səhər, nə də axşam şüa alır. Belə binaların sayını tapın.',
'Birinci sətirdə binaların sayı N (1 ≤ N ≤ 100000). İkinci sətirdə N tam ədəd: binaların qərbdən şərqə hündürlükləri (1-dən 10^9-a qədər).',
'Nə səhər, nə də axşam şüa alan binaların sayı.',
'6
3 1 2 5 4 5',
'3',
'Soldan sağa gedərək indiyədək görülən maksimumu saxlayın: bina ondan ciddi böyükdürsə, axşam şüa alır. Eyni şeyi sağdan sola da edin. Heç bir keçiddə işarələnməyən binaları sayın.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    vector<int> a(n);
    for (int &x : a) cin >> x;

    vector<bool> sunny(n, false);
    int best = 0;
    for (int i = 0; i < n; i++)
        if (a[i] > best) { best = a[i]; sunny[i] = true; }
    best = 0;
    for (int i = n - 1; i >= 0; i--)
        if (a[i] > best) { best = a[i]; sunny[i] = true; }

    int dark = 0;
    for (int i = 0; i < n; i++)
        if (!sunny[i]) dark++;
    cout << dark << "\n";
}'
    FROM topic t WHERE t.slug = 'week2' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('massiv'), ('maksimum')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Yalançılar şəhəri', 'MID',
'Səyyah qəribə bir şəhərə gəlir. Burada hər kəs ya həmişə düz danışır, ya da həmişə yalan. Meydanda N nəfər dayanıb və səyyah hər birindən soruşur: "Aranızda düz neçə yalançı var?" Hər kəs bir ədəd deyir.

Bu cavablara zidd olmadan meydanda ən çoxu neçə nəfər düz danışan ola bilər? Bəzən isə cavablar elədir ki, heç cür mümkün deyil.',
'Birinci sətirdə adamların sayı N (1 ≤ N ≤ 1000). İkinci sətirdə N tam ədəd: hər kəsin dediyi yalançı sayı (0-dan N-ə qədər).',
'Düz danışanların ən böyük mümkün sayı. Cavablar heç bir halda mümkün deyilsə, -1.',
'5
3 1 3 4 2',
'2',
'Yalançıların həqiqi sayı K olsun. Onda düz danışanlar məhz K deyənlərdir, yəni K deyənlərin sayı N − K olmalıdır. Hər K üçün neçə nəfərin K dediyini sayma massivində saxlayıb K-nı 0-dan başlayaraq yoxlayın.',
'#include <bits/stdc++.h>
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
}'
    FROM topic t WHERE t.slug = 'week2' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('massiv'), ('sayma'), ('məntiq')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Xalçaçı nənənin naxışı', 'MID',
'Xalçaçı nənə N sətir və M sütundan ibarət xalça toxuyub. Hər ilmə ya ağdır (.), ya da qırmızı (#). Naxış həm sol-sağ, həm də yuxarı-aşağı güzgü simmetriyasına malik olmalı idi, amma nənənin gözləri yorulub və bəzi ilmələr səhv düşüb.

Naxışın hər iki simmetriyaya malik olması üçün ən az neçə ilmənin rəngini dəyişmək lazımdır?',
'Birinci sətirdə N və M (1 ≤ N, M ≤ 500). Sonrakı N sətrin hər birində . və # simvollarından ibarət M uzunluqlu sətir.',
'Rəngi dəyişdiriləcək ilmələrin ən az sayı.',
'3 4
#..#
.#..
#...',
'2',
'Simmetriya xanaları qruplara bölür: (i, j) xanası öz güzgü əksləri ilə eyni rəngdə olmalıdır, bu isə ən çoxu 4 fərqli xanadır. Hər qrupda azlıqda qalan rəngi dəyişmək ən ucuzudur. Ortadakı sətir və sütunda qrupun kiçik olduğuna diqqət edin.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    int n, m;
    cin >> n >> m;
    vector<string> g(n);
    for (string &row : g) cin >> row;

    int changes = 0;
    for (int i = 0; i < (n + 1) / 2; i++) {
        for (int j = 0; j < (m + 1) / 2; j++) {
            set<pair<int,int>> cells = {
                {i, j}, {i, m - 1 - j}, {n - 1 - i, j}, {n - 1 - i, m - 1 - j}
            };
            int red = 0;
            for (auto c : cells)
                if (g[c.first][c.second] == ''#'') red++;
            changes += min(red, (int)cells.size() - red);
        }
    }
    cout << changes << "\n";
}'
    FROM topic t WHERE t.slug = 'week2' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('2D massiv'), ('simmetriya')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Tək qalan əlcək', 'EASY',
'Bağçada tənəffüs bitdi və müəllimə yerə tökülmüş əlcəkləri yığdı. Hər cütün iki tayında da eyni nömrə yazılıb və ayrı-ayrı cütlərin nömrələri fərqlidir. Müəllimə gördü ki, bir əlcəyin tayı yoxdur, qalanların hamısı cütdür.

Tayı itən əlcəyin nömrəsini tapın. Bunu heç bir siyahı saxlamadan edə bilərsinizmi?',
'Birinci sətirdə əlcəklərin sayı N (1 ≤ N ≤ 99999, N təkdir). İkinci sətirdə N tam ədəd: əlcəklərin nömrələri (1-dən 10^9-a qədər).',
'Tayı olmayan əlcəyin nömrəsi.',
'5
7 3 7 9 3',
'9',
'XOR əməliyyatında x ^ x = 0 və x ^ 0 = x. Bütün nömrələri bir-birinə XOR etsəniz, cütlər yox olur və yalnız tək qalan nömrə qalır.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    int result = 0;
    for (int i = 0; i < n; i++) {
        int x;
        cin >> x;
        result ^= x;
    }
    cout << result << "\n";
}'
    FROM topic t WHERE t.slug = 'week3' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('bit'), ('XOR')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Qarışqanın çəp yolu', 'MID',
'Hamamın döşəməsi A sətir və B sütun kvadrat kaşı ilə döşənib. Qarışqa bir küncdən çapraz qarşıdakı küncə düz xətt boyunca gedir. O, bəzən iki kaşının arasındakı xətti, bəzən isə düz dörd kaşının birləşdiyi nöqtəni keçir.

Qarışqa neçə kaşının içindən keçəcək? Kaşının yalnız küncünə toxunmaq onun içindən keçmək sayılmır.',
'Bir sətirdə iki tam ədəd A və B (1 ≤ A, B ≤ 10^9).',
'Qarışqanın içindən keçdiyi kaşıların sayı.',
'4 6',
'8',
'Hər dəfə xətt keçəndə qarışqa yeni kaşıya girir. Yatay və şaquli xətlərin sayını toplayın, amma künc nöqtələrində iki xətt eyni anda keçilir. Belə nöqtələrin sayı ƏBOB(A, B) ilə bağlıdır, nəticə A + B − ƏBOB(A, B) olur.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    long long a, b;
    cin >> a >> b;
    long long x = a, y = b;
    while (y != 0) {
        long long r = x % y;
        x = y;
        y = r;
    }
    cout << a + b - x << "\n";
}'
    FROM topic t WHERE t.slug = 'week3' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('ƏBOB'), ('riyaziyyat')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Zəhərli küzə', 'MID',
'Şahın zirzəmisində N küzə şərbət var və xəbər gəlir ki, düz birinə yuxu dərmanı qatılıb. Ziyafətə bir gecə qalıb. Dərman bir gecə ərzində təsir edir, ona görə cəmi bir sınaq keçirmək olar: hər keşikçi axşam istənilən sayda küzədən bir qurtum içir, səhər isə kimin yatıb qaldığına baxılır.

Hansı küzədə dərman olduğunu mütləq tapmaq üçün ən azı neçə keşikçi lazımdır?',
'Bir tam ədəd N (1 ≤ N ≤ 10^18).',
'Lazım olan keşikçilərin ən az sayı.',
'5',
'3',
'Hər keşikçinin səhər iki halı var: yatıb və ya yatmayıb. K keşikçi 2^K fərqli nəticə verir. Küzələri ikilik nömrələyin: i-ci keşikçi nömrəsinin i-ci biti 1 olan küzələrdən içir. Deməli, 2^K ≥ N olan ən kiçik K axtarılır.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    long long n;
    cin >> n;
    int guards = 0;
    while ((1LL << guards) < n) guards++;
    cout << guards << "\n";
}'
    FROM topic t WHERE t.slug = 'week3' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('bit'), ('ikilik')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Gecə növbətçiləri', 'MID',
'Muzeyin dəhlizində 1-dən N-ə qədər nömrələnmiş N lampa var və əvvəldə hamısı sönülüdür. Gecə dəhlizdən N növbətçi keçir. 1-ci növbətçi hər lampanın düyməsini basır, 2-ci növbətçi hər ikinci lampanın (2, 4, 6, ...), 3-cü növbətçi hər üçüncü lampanın (3, 6, 9, ...) və beləcə davam edir. Düymə yanan lampanı söndürür, sönülü lampanı yandırır.

Səhər direktor gələndə neçə lampa yanır?',
'Bir tam ədəd N (1 ≤ N ≤ 10^12).',
'Səhər yanan lampaların sayı.',
'10',
'3',
'k nömrəli lampanın düyməsi k-nın bölənlərinin sayı qədər basılır. Bölənlər cüt-cüt gəlir (d və k/d), ona görə say yalnız k tam kvadrat olanda tək olur. Cavab N-dən böyük olmayan tam kvadratların sayıdır.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    long long n;
    cin >> n;
    long long k = 0;
    while ((k + 1) * (k + 1) <= n) k++;
    cout << k << "\n";
}'
    FROM topic t WHERE t.slug = 'week4' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('bölənlər'), ('riyaziyyat')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Sıfır sevən robot', 'MID',
'Robot Zero yalnız sıfırları sevir. Ona bir ədəd göstərəndə sondan başlayıb ardıcıl gələn sıfırların hər birinə görə bir dəfə "bip" edir və ilk başqa rəqəmdə susur. Məsələn, 5000 üçün 3 dəfə, 1020 üçün 1 dəfə "bip" edir.

Lalə robota 1 · 2 · 3 · ... · N hasilini göstərmək istəyir. Hasil o qədər böyükdür ki, ekrana sığmır, amma Lalə robotun neçə dəfə "bip" edəcəyini əvvəlcədən bilir. Bəs siz?',
'Bir tam ədəd N (1 ≤ N ≤ 10^18).',
'Robotun neçə dəfə "bip" edəcəyi.',
'10',
'2',
'Sondakı hər sıfır bir 2 və bir 5 vuruğundan yaranır, 2-lər isə həmişə artıqlaması ilə var. Ona görə 5 vuruqlarını sayın: N/5 ədəd 5-in, N/25 ədəd 25-in (daha bir vuruq) bölünəni var və s.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    long long n;
    cin >> n;
    long long zeros = 0;
    while (n > 0) {
        n /= 5;
        zeros += n;
    }
    cout << zeros << "\n";
}'
    FROM topic t WHERE t.slug = 'week4' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('faktorial'), ('bölənlər')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Kənddəki şayiə', 'MID',
'Bazar ertəsi səhər sirri yalnız Gülnaz xala bilir. Hər gün sirri bilən hər kəs onu hələ bilməyən K yeni adama danışır və hamı fərqli adamlara danışır. Öyrənənlər ertəsi gündən onlar da danışmağa başlayır.

N gün keçəndən sonra sirri neçə nəfər biləcək? Dünyada adam çatışmazlığı olmadığını fərz edin. Cavab böyük ola bildiyi üçün onu 10^9 + 7-yə bölünəndə alınan qalıq kimi çap edin.',
'Bir sətirdə iki tam ədəd N (0 ≤ N ≤ 10^18) və K (1 ≤ K ≤ 10^9).',
'N gündən sonra sirri bilənlərin sayının 10^9 + 7-yə qalığı.',
'3 2',
'27',
'Bir gündə bilənlərin sayı K + 1 dəfə artır: köhnə bilənlər qalır, hər biri K yeni adam əlavə edir. Cavab (K + 1)^N-dir. N çox böyükdür, ona görə sürətli qüvvətə yüksəltmə lazımdır.',
'#include <bits/stdc++.h>
using namespace std;

const long long MOD = 1000000007;

int main(){
    long long n, k;
    cin >> n >> k;
    long long base = (k + 1) % MOD, result = 1;
    while (n > 0) {
        if (n % 2 == 1) result = result * base % MOD;
        base = base * base % MOD;
        n /= 2;
    }
    cout << result << "\n";
}'
    FROM topic t WHERE t.slug = 'week4' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('modul'), ('sürətli qüvvət')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Köhnə lövhədəki söz', 'MID',
'Arxeoloqlar qədim məbəddə daş lövhə tapıblar. Məbədin ustaları yalnız soldan və sağdan eyni oxunan sözlər yazırdılar. Lakin bir usta yorğun imiş və ola bilsin ki, sözə bir artıq hərf həkk edib.

Lövhədəki söz ustaların qaydasına uyğundurmu, yaxud ondan düz bir hərf silməklə uyğunlaşdırmaq olarmı?',
'Bir sətirdə kiçik latın hərflərindən ibarət söz (uzunluğu 1-dən 100000-ə qədər).',
'Söz palindromdursa və ya bir hərf silməklə palindrom olursa "BELE", əks halda "XEYR".',
'masam',
'BELE',
'İki göstərici ilə uclardan ortaya gedin. İlk uyğunsuzluqda artıq hərf ya soldakı, ya da sağdakıdır: hər iki halda qalan hissənin palindrom olduğunu bir dəfə yoxlamaq kifayətdir.',
'#include <bits/stdc++.h>
using namespace std;

bool isPal(const string &s, int l, int r){
    while (l < r) {
        if (s[l] != s[r]) return false;
        l++; r--;
    }
    return true;
}

int main(){
    string s;
    cin >> s;
    int l = 0, r = (int)s.size() - 1;
    while (l < r && s[l] == s[r]) { l++; r--; }

    bool ok = l >= r || isPal(s, l + 1, r) || isPal(s, l, r - 1);
    cout << (ok ? "BELE" : "XEYR") << "\n";
}'
    FROM topic t WHERE t.slug = 'week5' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('sətir'), ('iki göstərici')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Oğurlanmış boyunbağı', 'MID',
'Muzeydən muncuq boyunbağı oğurlanıb. Polis bazarda oxşar bir boyunbağı tapır. Kataloqda muncuqların rəngləri hərflərlə yazılıb, amma boyunbağı dairəvidir: yazını istənilən muncuqdan başlamaq olar. Üstəlik, boyunbağını tərsinə çevirəndə rənglər əks istiqamətdə oxunur.

Bazardakı boyunbağı muzeydəki ola bilərmi?',
'Birinci sətirdə kataloqdakı yazı, ikinci sətirdə bazardakı boyunbağının yazısı. Hər ikisi kiçik latın hərflərindən ibarətdir (uzunluq 1-dən 1000-ə qədər).',
'Eyni boyunbağı ola bilərsə "BELE", əks halda "XEYR".',
'qamsa
maqas',
'BELE',
'Uzunluqlar bərabər olmalıdır. Kataloq yazısını özünə birləşdirsəniz (s + s), onun bütün fırlanmaları alt-sətir kimi görünür. Bazardakı yazını və onun tərsini bu ikiqat sətirdə axtarın.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    string a, b;
    cin >> a >> b;
    string twice = a + a;
    string rev(b.rbegin(), b.rend());

    bool ok = a.size() == b.size() &&
        (twice.find(b) != string::npos || twice.find(rev) != string::npos);
    cout << (ok ? "BELE" : "XEYR") << "\n";
}'
    FROM topic t WHERE t.slug = 'week5' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('sətir'), ('fırlanma')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'İlişən klaviatura', 'MID',
'Elvin köhnə noutbukunda şifrəsini yazır, amma klaviatura ilişir: bir düyməni basanda hərf bir dəfə yox, bir neçə dəfə ardıcıl çıxa bilər. Hərf heç vaxt itmir və yeri dəyişmir.

Ekranda bir yazı görünür. Elvin doğrudan da öz şifrəsini yazmış ola bilərmi?',
'Birinci sətirdə Elvinin şifrəsi, ikinci sətirdə ekrandakı yazı. Hər ikisi kiçik latın hərflərindən ibarətdir (uzunluq 1-dən 100000-ə qədər).',
'Mümkündürsə "BELE", əks halda "XEYR".',
'salam
ssalaaam',
'BELE',
'Hər sətirdə bir göstərici saxlayın. Hərflər uyğundursa, hər ikisini irəli çəkin; uyğun deyilsə, ekrandakı hərf yalnız əvvəlki hərfin təkrarı ola bilər. Sonda şifrənin bütün hərfləri istifadə olunmalıdır.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    string want, seen;
    cin >> want >> seen;

    size_t i = 0;
    bool ok = true;
    for (size_t j = 0; j < seen.size(); j++) {
        if (i < want.size() && want[i] == seen[j]) i++;
        else if (j == 0 || seen[j] != seen[j - 1]) { ok = false; break; }
    }
    if (i < want.size()) ok = false;
    cout << (ok ? "BELE" : "XEYR") << "\n";
}'
    FROM topic t WHERE t.slug = 'week5' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('sətir'), ('iki göstərici')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Bal sevən ayı', 'MID',
'Ayı Məstan arıçının pətəklərini tapıb. N pətək var və i-ci pətəkdə A[i] qaşıq bal var. Arıçı düz H saatdan sonra qayıdacaq. Məstan bir sürət seçir: saatda K qaşıq. Hər saat bir pətəyin başında oturur və ondan K qaşıq yeyir. Pətəkdə K qaşıqdan az qalıbsa, onu bitirir və həmin saatın sonuna qədər dincəlir.

Məstan qarnını ağrıtmaq istəmir. Arıçı qayıdana qədər bütün balı yeyib bitirmək üçün ən kiçik K nə qədər olmalıdır?',
'Birinci sətirdə N və H (1 ≤ N ≤ 100000, N ≤ H ≤ 10^9). İkinci sətirdə N tam ədəd A[i] (1 ≤ A[i] ≤ 10^9).',
'Ən kiçik uyğun K (tam ədəd).',
'4 8
3 6 7 11',
'4',
'Sürət artdıqca lazım olan vaxt yalnız azalır, ona görə cavabı binar axtarışla tapmaq olar. Verilmiş K üçün vaxt hər pətəyin yuxarı yuvarlaqlaşdırılmış A[i] / K qiymətlərinin cəmidir.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    long long h;
    cin >> n >> h;
    vector<long long> a(n);
    for (auto &x : a) cin >> x;

    long long lo = 1, hi = *max_element(a.begin(), a.end());
    while (lo < hi) {
        long long mid = (lo + hi) / 2;
        long long hours = 0;
        for (long long x : a) hours += (x + mid - 1) / mid;
        if (hours <= h) hi = mid;
        else lo = mid + 1;
    }
    cout << lo << "\n";
}'
    FROM topic t WHERE t.slug = 'week7' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('binar axtarış')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Yallı dəstəsi', 'EASY',
'Məktəbin bayramı üçün yallı dəstəsi yığılır. N şagird yazılıb, səhnəyə isə düz K nəfər çıxacaq. Rəqs müəllimi istəyir ki, dəstə səliqəli görünsün: ən hündür və ən alçaq rəqqasın boy fərqi mümkün qədər kiçik olsun.

Bu fərq ən azı neçə santimetr ola bilər?',
'Birinci sətirdə N və K (1 ≤ K ≤ N ≤ 100000). İkinci sətirdə N tam ədəd: şagirdlərin boyları (1-dən 10^9-a qədər).',
'Seçilmiş dəstədə ən böyük və ən kiçik boyun ən kiçik mümkün fərqi.',
'6 3
150 172 149 160 171 170',
'2',
'Boyları sıralayın. Ən yaxşı dəstə həmişə sıralanmış massivdə yan-yana duran K nəfərdir, ona görə bütün belə pəncərələrin son və ilk elementinin fərqini yoxlamaq kifayətdir.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    int n, k;
    cin >> n >> k;
    vector<int> a(n);
    for (int &x : a) cin >> x;
    sort(a.begin(), a.end());

    int best = INT_MAX;
    for (int i = 0; i + k <= n; i++)
        best = min(best, a[i + k - 1] - a[i]);
    cout << best << "\n";
}'
    FROM topic t WHERE t.slug = 'week7' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('sort'), ('pəncərə')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Küsülü pişiklər', 'MID',
'Sevinc nənənin K pişiyi var və hamısı bir-birindən küsüb. Uzun hasarın üstündə pişiklərin oturduğu N yastıq var, hər yastığın yeri məlumdur. Pişiklər bir-birinə nə qədər yaxın otursa, o qədər çox mırıldayırlar, ona görə nənə ən yaxın iki pişiyin arasındakı məsafəni mümkün qədər böyütmək istəyir.

Hər yastıqda ən çoxu bir pişik otura bilər. Nənə ən yaxşı halda hansı məsafəni təmin edə bilər?',
'Birinci sətirdə N və K (2 ≤ K ≤ N ≤ 100000). İkinci sətirdə N fərqli tam ədəd: yastıqların yerləri (0-dan 10^9-a qədər).',
'Ən yaxın iki pişik arasındakı məsafənin ən böyük mümkün qiyməti.',
'5 3
1 9 2 8 4',
'3',
'Məsafəni D götürün və soruşun: pişikləri aralarında ən azı D olmaqla yerləşdirmək olarmı? Yastıqları sıralayıb hər pişiyi mümkün ən sol yastığa qoymaqla bu yoxlanır. D böyüdükcə iş yalnız çətinləşir, deməli D-ni binar axtarışla tapmaq olar.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    int n, k;
    cin >> n >> k;
    vector<int> a(n);
    for (int &x : a) cin >> x;
    sort(a.begin(), a.end());

    int lo = 1, hi = a[n - 1] - a[0];
    while (lo < hi) {
        int mid = lo + (hi - lo + 1) / 2;
        int placed = 1, last = a[0];
        for (int x : a)
            if (x - last >= mid) { placed++; last = x; }
        if (placed >= k) lo = mid;
        else hi = mid - 1;
    }
    cout << lo << "\n";
}'
    FROM topic t WHERE t.slug = 'week7' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('sort'), ('binar axtarış')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Qapılı bağ', 'EASY',
'Şahzadə sehrli bağdan alma yığıb qayıdır. Çıxışa qədər N qapı var və hər qapıda bir keşikçi dayanıb. Hər keşikçi eyni şeyi tələb edir: "Əlindəki almaların yarısını, üstəlik daha bir alma ver!"

Şahzadə bütün qapılardan keçəndən sonra əlində M alma qaldı. Heç bir alma kəsilməyib. Şahzadə bağdan neçə alma yığmışdı?',
'Bir sətirdə iki tam ədəd: qapıların sayı N (1 ≤ N ≤ 40) və sonda qalan almaların sayı M (0 ≤ M ≤ 1000).',
'Əvvəldə yığılmış almaların sayı.',
'3 1',
'22',
'Hekayəni sondan əvvələ danışın. Qapıdan sonra x alma qalıbsa, qapıdan əvvəl 2 · (x + 1) alma olub. Baza: 0 qapı qalanda cavab M-dir. Rekursiv addım: bir qapını geri qaytarıb qalan N − 1 qapı üçün eyni sualı verin.',
'#include <bits/stdc++.h>
using namespace std;

long long before(int gates, long long apples){
    if (gates == 0) return apples;
    return before(gates - 1, 2 * (apples + 1));
}

int main(){
    int n;
    long long m;
    cin >> n >> m;
    cout << before(n, m) << "\n";
}'
    FROM topic t WHERE t.slug = 'week8' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('rekursiya')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Saxta sikkə', 'MID',
'Zərgərin N qızıl sikkəsi var. Hamısı eyni görünür, amma biri saxtadır və digərlərindən bir az yüngüldür. Zərgərin yalnız iki gözlü tərəzisi var: hər çəkidə tərəzi hansı gözün yüngül olduğunu və ya gözlərin bərabər olduğunu göstərir. Çəki daşı yoxdur.

Zərgər bəxtə güvənmir. Ən pis halda belə saxta sikkəni mütləq tapmaq üçün ən azı neçə çəki lazımdır?',
'Bir tam ədəd N: sikkələrin sayı (1 ≤ N ≤ 10^18).',
'Lazım olan ən az çəki sayı.',
'8',
'2',
'Bir çəkinin üç nəticəsi var, ona görə sikkələri iki yox, mümkün qədər bərabər üç hissəyə bölün: ikisi tərəziyə, biri kənara. Ən pis halda saxta sikkə ən böyük hissədə, yəni yuxarı yuvarlaqlaşdırılmış N / 3 sikkənin içində qalır. Baza: 1 sikkə üçün çəki lazım deyil.',
'#include <bits/stdc++.h>
using namespace std;

int weighings(long long n){
    if (n == 1) return 0;
    return 1 + weighings((n + 2) / 3);
}

int main(){
    long long n;
    cin >> n;
    cout << weighings(n) << "\n";
}'
    FROM topic t WHERE t.slug = 'week8' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('rekursiya'), ('məntiq')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Qatlanan kağız', 'MID',
'Nigar uzun kağız zolağı masaya qoyur və sağ yarısını sol yarısının üstünə qatlayır. Sonra alınan zolağı yenə eyni qaydada, sağdan sola, ortadan qatlayır. Bunu N dəfə təkrarlayır və kağızı ilkin vəziyyətinə qaytarıb açır.

Kağızda 2^N − 1 qat izi qalır. Bəzi izlər çuxur, bəziləri qabar formadadır. Bir dəfə qatlayanda yeganə iz çuxur olur. İki dəfə qatlayanda soldan sağa izlər belədir: çuxur, çuxur, qabar.

Soldan K-cı iz hansı formadadır?',
'Bir sətirdə iki tam ədəd N (1 ≤ N ≤ 60) və K (1 ≤ K ≤ 2^N − 1).',
'Çuxur üçün "CUXUR", qabar üçün "QABAR".',
'2 3',
'QABAR',
'Ortadakı iz həmişə çuxurdur, sol yarı N − 1 dəfə qatlanmış zolağın özüdür. Sağ yarı isə sol yarının üstünə qatlandığı üçün onun güzgü əksidir və formaları tərsinədir. K ortadan sağdadırsa, simmetrik yerə keçib cavabı çevirin.',
'#include <bits/stdc++.h>
using namespace std;

// true = çuxur
bool isValley(int n, long long k){
    long long middle = 1LL << (n - 1);
    if (k == middle) return true;
    if (k < middle) return isValley(n - 1, k);
    return !isValley(n - 1, 2 * middle - k);
}

int main(){
    int n;
    long long k;
    cin >> n >> k;
    cout << (isValley(n, k) ? "CUXUR" : "QABAR") << "\n";
}'
    FROM topic t WHERE t.slug = 'week8' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('rekursiya'), ('simmetriya')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'İki qardaşın mirası', 'MID',
'Ata iki oğluna N qədim əşya miras qoyub və bir şərt yazıb: "Heç nəyi satmayın, heç nəyi sındırmayın. Elə bölün ki, aranızdakı fərq mümkün qədər az olsun". Hər əşyanın qiyməti məlumdur.

Qardaşların aldığı payların qiymətləri arasındakı fərq ən azı nə qədər ola bilər?',
'Birinci sətirdə N (1 ≤ N ≤ 20). İkinci sətirdə N tam ədəd: əşyaların qiymətləri (1-dən 10^6-ya qədər).',
'Payların qiymətləri arasındakı ən kiçik mümkün fərq.',
'5
8 7 6 5 4',
'0',
'Hər əşya üçün iki seçim var: birinci qardaşa və ya ikinci qardaşa. Fərqi arqument kimi daşıyan rekursiya bütün 2^N bölgünü yoxlayır. "Ən bahalını az alana ver" qaydası nümunədə belə səhv nəticə verir.',
'#include <bits/stdc++.h>
using namespace std;

int n;
vector<long long> a;
long long best = LLONG_MAX;

void split(int i, long long diff){
    if (i == n) {
        best = min(best, llabs(diff));
        return;
    }
    split(i + 1, diff + a[i]);
    split(i + 1, diff - a[i]);
}

int main(){
    cin >> n;
    a.resize(n);
    for (auto &x : a) cin >> x;
    split(0, 0);
    cout << best << "\n";
}'
    FROM topic t WHERE t.slug = 'week9' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('backtracking'), ('alt çoxluq')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Toy şəkli', 'MID',
'Toyda N qohum şəkil çəkdirmək üçün bir cərgədə düzülür. Fotoqrafa xəbərdarlıq ediblər: bəzi qohumlar bir-biri ilə danışmır və yan-yana dursalar, şəkildə üzləri turş çıxacaq.

Fotoqraf qohumları neçə fərqli qaydada düzə bilər ki, danışmayan heç bir cüt yan-yana durmasın? Cərgənin tərsinə çevrilmişi fərqli düzülüş sayılır.',
'Birinci sətirdə N və M (1 ≤ N ≤ 9, 0 ≤ M ≤ 36). Sonrakı M sətrin hər birində danışmayan iki qohumun nömrəsi (1-dən N-ə qədər). Hər cüt ən çoxu bir dəfə verilir.',
'Uyğun düzülüşlərin sayı.',
'4 2
1 2
3 4',
'8',
'Cərgəni soldan sağa bir-bir doldurun. Hər yerə hələ istifadə olunmamış və əvvəlki qohumla danışan birini qoyun, sonra seçimi geri götürüb növbətisini sınayın. Yararsız budağı dərhal kəsmək işi xeyli azaldır.',
'#include <bits/stdc++.h>
using namespace std;

int n, m;
bool enemy[10][10], used[10];
long long ways = 0;

void place(int count, int last){
    if (count == n) { ways++; return; }
    for (int x = 1; x <= n; x++) {
        if (used[x] || enemy[last][x]) continue;
        used[x] = true;
        place(count + 1, x);
        used[x] = false;
    }
}

int main(){
    cin >> n >> m;
    for (int i = 0; i < m; i++) {
        int a, b;
        cin >> a >> b;
        enemy[a][b] = enemy[b][a] = true;
    }
    place(0, 0);
    cout << ways << "\n";
}'
    FROM topic t WHERE t.slug = 'week9' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('backtracking'), ('permutasiya')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Unudulmuş seyf kodu', 'MID',
'Professor seyfinin kodunu unudub. Yadında yalnız bunlar qalıb: kod N rəqəmdən ibarətdir, hər rəqəm 1-dən K-ya qədərdir, yan-yana iki eyni rəqəm yoxdur və bütün rəqəmlərin cəmi S-dir.

Professor ən pis halda neçə kod yoxlamalı olacaq, yəni bu şərtlərə uyğun neçə kod var?',
'Bir sətirdə üç tam ədəd N, K və S (1 ≤ N ≤ 8, 1 ≤ K ≤ 9, 1 ≤ S ≤ 72).',
'Şərtlərə uyğun kodların sayı.',
'3 3 6',
'6',
'Kodu rəqəm-rəqəm qurun və son rəqəmi, qalan cəmi yadda saxlayın. Qalan cəm mənfi olanda və ya qalan yerlərə ən böyük rəqəmləri yazsanız belə çatmayanda həmin budağı davam etdirməyə ehtiyac yoxdur.',
'#include <bits/stdc++.h>
using namespace std;

int n, k;
long long found = 0;

void build(int left, int last, int rest){
    if (left == 0) {
        if (rest == 0) found++;
        return;
    }
    if (rest < left || rest > left * k) return;
    for (int d = 1; d <= k; d++)
        if (d != last) build(left - 1, d, rest - d);
}

int main(){
    int s;
    cin >> n >> k >> s;
    build(n, 0, s);
    cout << found << "\n";
}'
    FROM topic t WHERE t.slug = 'week9' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('backtracking'), ('kəsmə')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Dalan xətti', 'MID',
'Stansiyaya 1, 2, ..., N nömrəli vaqonlar bu sıra ilə gəlir. Çıxışdan əvvəl bir dalan var: vaqonu ora salmaq olar, amma dalandan yalnız ən son girən vaqon çıxa bilər. Hər vaqon dalana girməli və sonra çıxış yoluna keçməlidir, geri qayıtmaq olmaz.

Rəis vaqonların çıxışda hansı sıra ilə düzülməsini istədiyini deyir. Manevrçi bunu bacararmı?',
'Birinci sətirdə N (1 ≤ N ≤ 100000). İkinci sətirdə 1-dən N-ə qədər ədədlərin istənilən çıxış sırası.',
'Mümkündürsə "BELE", əks halda "XEYR".',
'5
3 2 5 4 1',
'BELE',
'Dalan stack-dir. Vaqonları növbə ilə stack-ə salın və stack-in üstündəki vaqon çıxışda növbəti istənilən vaqondursa, onu dərhal çıxarın. Sonda stack boşdursa, sıra mümkündür.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    vector<int> want(n);
    for (int &x : want) cin >> x;

    stack<int> siding;
    int next = 0;
    for (int wagon = 1; wagon <= n; wagon++) {
        siding.push(wagon);
        while (!siding.empty() && siding.top() == want[next]) {
            siding.pop();
            next++;
            if (next == n) break;
        }
    }
    cout << (siding.empty() ? "BELE" : "XEYR") << "\n";
}'
    FROM topic t WHERE t.slug = 'week10' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('stack')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Sehrbazın kartları', 'EASY',
'Sehrbaz üzərində 1-dən N-ə qədər ədədlər yazılmış kartları dəst halında tutur: 1 ən üstdə, N ən altdadır. Sonra eyni hərəkəti təkrarlayır: üstdəki kartı masaya atır, növbəti kartı isə dəstin altına qoyur. Əlində bir kart qalanda dayanır.

Tamaşaçı həmin kartı əvvəlcədən təxmin etməlidir. Hansı kart qalacaq?',
'Bir tam ədəd N (1 ≤ N ≤ 100000).',
'Sehrbazın əlində qalan kartın nömrəsi.',
'6',
'4',
'Dəst növbə (queue) kimi işləyir: kartlar öndən götürülür, arxaya qoyulur. Bir element qalana qədər öndəkini atın, növbətini isə arxaya keçirin.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    queue<int> cards;
    for (int i = 1; i <= n; i++) cards.push(i);

    while (cards.size() > 1) {
        cards.pop();
        cards.push(cards.front());
        cards.pop();
    }
    cout << cards.front() << "\n";
}'
    FROM topic t WHERE t.slug = 'week10' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('queue')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Konsert növbəsi', 'MID',
'Konsert kassasının qarşısında N nəfər növbədə dayanıb. Hər kəs önə baxır və önündəki adamları bir-bir görür, ta ki boyu onun boyundan kiçik olmayan birinə rast gələnə qədər. Həmin adamı da görür, amma ondan irəlini artıq görmür.

Hər kəsin gördüyü adamların sayını toplasaq, neçə alınar?',
'Birinci sətirdə N (1 ≤ N ≤ 100000). İkinci sətirdə N tam ədəd: növbənin önündən başlayaraq adamların boyları (1-dən 10^9-a qədər).',
'Hamının gördüyü adamların ümumi sayı.',
'5
5 3 4 2 6',
'8',
'i-ci adamın baxışını kəsən, öndəki ən yaxın "boyu kiçik olmayan" adamın yerini bilmək lazımdır. Boyları azalan sırada saxlayan stack-dən indiki adamdan kiçikləri silin: üstdə qalan həmin adamdır. Hər adam stack-ə bir dəfə girib bir dəfə çıxır. Cəm int-ə sığmaya bilər.',
'#include <bits/stdc++.h>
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
}'
    FROM topic t WHERE t.slug = 'week10' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('stack'), ('monoton stack')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Gecə körpüsü', 'MID',
'N dost qaranlıq gecədə köhnə körpünün qarşısındadır. Körpü eyni anda ən çoxu iki nəfəri saxlayır, dostların isə cəmi bir fənəri var və fənərsiz körpüyə çıxmaq olmaz. Fənəri atmaq da olmaz, onu kimsə geri gətirməlidir.

Hər dostun körpünü keçmə vaxtı məlumdur. İki nəfər birlikdə gedəndə yavaş olanın sürəti ilə gedirlər. Hamının qarşı tərəfə keçməsi üçün ən azı neçə dəqiqə lazımdır?',
'Birinci sətirdə dostların sayı N (1 ≤ N ≤ 1000). İkinci sətirdə N tam ədəd: hər dostun körpünü keçmə vaxtı, dəqiqə ilə (1-dən 10^6-ya qədər).',
'Hamının keçməsi üçün lazım olan ən az vaxt.',
'4
1 2 5 10',
'17',
'Vaxtları sıralayın və hər addımda iki ən yavaş dostu keçirin. Bunun iki yolu var: ən sürətli dost hərəsini ayrıca ötürür, yaxud iki ən sürətli dost fənəri daşıyır və iki yavaş birlikdə keçir. Hər dəfə ucuzunu seçin, 3 və daha az dost qalanda ayrıca hesablayın.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    vector<long long> a(n);
    for (auto &x : a) cin >> x;
    sort(a.begin(), a.end());

    long long total = 0;
    while (n > 3) {
        long long escort = 2 * a[0] + a[n - 2] + a[n - 1];
        long long together = a[0] + 2 * a[1] + a[n - 1];
        total += min(escort, together);
        n -= 2;
    }
    if (n == 3) total += a[0] + a[1] + a[2];
    else total += a[n - 1];
    cout << total << "\n";
}'
    FROM topic t WHERE t.slug = 'week11' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('greedy'), ('sort')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Səhrada karvan', 'MID',
'Karvan uzunluğu L kilometr olan səhranı keçir. Dəvələr doyunca su içəndən sonra ən çoxu T kilometr yol gedə bilir. Yolda N quyu var və hər quyuda dayanmaq vaxt aparır, ona görə karvanbaşı mümkün qədər az dayanmaq istəyir.

Karvan yola çıxanda dəvələr doyunca su içib. Səhranı keçmək üçün ən azı neçə quyuda dayanmaq lazımdır?',
'Birinci sətirdə N, L və T (1 ≤ N ≤ 100000, 2 ≤ L ≤ 10^9, 1 ≤ T ≤ 10^9). İkinci sətirdə N fərqli tam ədəd: quyuların başlanğıcdan məsafələri (1-dən L − 1-ə qədər, istənilən sırada).',
'Dayanacaqların ən az sayı. Səhranı keçmək mümkün deyilsə, -1.',
'5 25 10
14 4 9 21 18',
'2',
'Quyuları sıralayın. Hər dəfə çata bildiyiniz ən uzaq quyuya qədər dayanmadan gedin: daha tez dayanmaq heç vaxt üstünlük vermir. Növbəti nöqtəyə (quyuya və ya səhranın sonuna) çatmaq mümkün deyilsə, sonuncu keçdiyiniz quyuda dayanın.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    long long n, len, t;
    cin >> n >> len >> t;
    vector<long long> w(n);
    for (auto &x : w) cin >> x;
    sort(w.begin(), w.end());
    w.push_back(len);

    long long lastDrink = 0, prev = 0;
    int stops = 0;
    for (long long x : w) {
        if (x - prev > t) { cout << -1 << "\n"; return 0; }
        if (x - lastDrink > t) { lastDrink = prev; stops++; }
        prev = x;
    }
    cout << stops << "\n";
}'
    FROM topic t WHERE t.slug = 'week11' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('greedy')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Limonad köşkü', 'EASY',
'Balaca Tural limonad satır. Bir stəkan 5 manatdır. Müştərilər növbə ilə gəlir, hər biri bir stəkan alır və 5, 10 və ya 20 manatlıq bir əskinas verir. Tural hər müştəriyə qalığı dərhal qaytarmalıdır, amma səhər kassası tamam boşdur.

Tural bütün müştərilərə qalığı qaytara biləcəkmi?',
'Birinci sətirdə müştərilərin sayı N (1 ≤ N ≤ 100000). İkinci sətirdə N ədəd: növbə ilə verilən əskinaslar (5, 10 və ya 20).',
'Hamıya qalıq çatırsa "BELE", əks halda "XEYR".',
'5
5 5 5 10 20',
'BELE',
'5 manatlıq ən qiymətli əskinasdır, çünki hər qalıqda işə yarayır. Ona görə 20 manata qalıq verəndə əvvəl 10 + 5, yalnız o mümkün olmayanda 5 + 5 + 5 verin.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    int five = 0, ten = 0;
    bool ok = true;
    for (int i = 0; i < n; i++) {
        int x;
        cin >> x;
        if (x == 5) five++;
        else if (x == 10) { five--; ten++; }
        else if (ten > 0) { ten--; five--; }
        else five -= 3;
        if (five < 0) ok = false;
    }
    cout << (ok ? "BELE" : "XEYR") << "\n";
}'
    FROM topic t WHERE t.slug = 'week11' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('greedy'), ('qalıq pul')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Dairəvi bağdakı arılar', 'MID',
'Dairəvi bağda N alma ağacı var: 1-ci ağacın qonşuları 2-ci və N-ci ağaclardır. Hər ağacda bir arı yuvası var. Bağban bir ağacdan alma yığan kimi həm o ağacın, həm də qonşu ağacların arıları oyanır, ona görə qonşu iki ağacın hər ikisindən yığmaq olmaz.

Hər ağacdakı alma sayı məlumdur. Bağban ən çoxu neçə alma yığa bilər?',
'Birinci sətirdə N (1 ≤ N ≤ 100000). İkinci sətirdə N tam ədəd: ağaclardakı almaların sayı (0-dan 10^9-a qədər).',
'Yığıla bilən almaların ən böyük sayı.',
'5
6 1 3 9 8',
'15',
'Bir sırada düzülmüş ağaclar üçün sadə DP var: hər ağacda "yığ" (əvvəlkindən əvvəlkinin cavabı + bu ağac) və ya "keç" seçimi. Dairəni açmaq üçün iki hala baxın: birinci ağac ümumiyyətlə istifadə olunmur, yaxud sonuncu ağac istifadə olunmur. N = 1 halını ayrıca yoxlayın.',
'#include <bits/stdc++.h>
using namespace std;

long long bestLine(const vector<long long> &a, int from, int to){
    long long skip = 0, take = 0;     // əvvəlkindən əvvəlki və əvvəlki cavab
    for (int i = from; i < to; i++) {
        long long now = max(take, skip + a[i]);
        skip = take;
        take = now;
    }
    return take;
}

int main(){
    int n;
    cin >> n;
    vector<long long> a(n);
    for (auto &x : a) cin >> x;
    if (n == 1) cout << a[0] << "\n";
    else cout << max(bestLine(a, 0, n - 1), bestLine(a, 1, n)) << "\n";
}'
    FROM topic t WHERE t.slug = 'week12' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('DP'), ('dairə')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Qalanın sınıq pilləkəni', 'MID',
'Qız qalasının gizli pilləkənində N pillə var, amma illər keçdikcə onlardan bəziləri çürüyüb və üstünə basmaq olmaz. Səyyah bir addımda 1, 2 və ya 3 pillə qalxa bilir. O, yerdən (0-cı pillə) başlayır və düz N-ci pilləyə çatmalıdır.

Səyyah yuxarıya neçə fərqli yolla qalxa bilər? Cavabı 10^9 + 7-yə bölünəndə alınan qalıq kimi çap edin.',
'Birinci sətirdə N və K (2 ≤ N ≤ 100000, 0 ≤ K < N). İkinci sətirdə K fərqli tam ədəd: çürük pillələrin nömrələri (1-dən N − 1-ə qədər). K = 0 olanda ikinci sətir boşdur.',
'Yolların sayının 10^9 + 7-yə qalığı.',
'5 1
3',
'5',
'ways[i] i-ci pilləyə gəlmə yollarının sayı olsun. Son addım 1, 2 və ya 3 pillə ola bilər, ona görə ways[i] əvvəlki üç qiymətin cəmidir. Çürük pillə üçün ways[i] = 0 götürün, başlanğıcda ways[0] = 1.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    const long long MOD = 1000000007;
    int n, k;
    cin >> n >> k;
    vector<bool> broken(n + 1, false);
    for (int i = 0; i < k; i++) {
        int x;
        cin >> x;
        broken[x] = true;
    }

    vector<long long> ways(n + 1, 0);
    ways[0] = 1;
    for (int i = 1; i <= n; i++) {
        if (broken[i]) continue;
        for (int step = 1; step <= 3 && step <= i; step++)
            ways[i] = (ways[i] + ways[i - step]) % MOD;
    }
    cout << ways[n] << "\n";
}'
    FROM topic t WHERE t.slug = 'week12' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('DP'), ('modul')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Əjdahanın sikkələri', 'MID',
'Körpünü qoruyan əjdaha keçid üçün düz S qızıl istəyir: nə az, nə çox, qalıq da qaytarmır. Bu ölkədə N növ sikkə var və cəngavərin hər növdən istədiyi qədər sikkəsi var. Amma əjdaha tənbəldir və sikkə saymağı sevmir, ona görə cəngavər mümkün qədər az sikkə verməlidir.

Cəngavər ən azı neçə sikkə ilə keçə bilər?',
'Birinci sətirdə N və S (1 ≤ N ≤ 50, 1 ≤ S ≤ 100000). İkinci sətirdə N fərqli tam ədəd: sikkələrin dəyərləri (1-dən 100000-ə qədər).',
'Sikkələrin ən az sayı. Düz S yığmaq mümkün deyilsə, -1.',
'3 6
1 3 4',
'2',
'best[x] məbləği üçün lazım olan ən az sikkə sayı olsun. Son verilən sikkə c-dirsə, qalan x − c məbləği də ən yaxşı şəkildə yığılmalıdır: best[x] = min(best[x − c]) + 1. Nümunədə acgöz seçim 4 + 1 + 1, düzgün cavab isə 3 + 3-dür.',
'#include <bits/stdc++.h>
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
}'
    FROM topic t WHERE t.slug = 'week12' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('DP'), ('sikkə')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Ədviyyatçının tərəzisi', 'MID',
'Ədviyyatçının iki gözlü tərəzisi və N çəki daşı var. Müştəri düz W qram zəfəran istəyir. Zəfəranı sol gözə qoyurlar, daşları isə hər iki gözə qoymaq olar: sol gözdəki daş zəfəranla birlikdə çəkilir. Hər daş ən çoxu bir dəfə istifadə olunur, bəzilərini kənarda saxlamaq da olar.

Ədviyyatçı bu daşlarla düz W qram ölçə bilərmi?',
'Birinci sətirdə N və W (1 ≤ N ≤ 100, 1 ≤ W ≤ 10000). İkinci sətirdə N tam ədəd: daşların çəkiləri (1-dən 100-ə qədər).',
'Ölçə bilərsə "BELE", əks halda "XEYR".',
'3 5
1 3 9',
'BELE',
'Hər daşın üç halı var: sağ göz (+), sol göz (−), kənar (0). Məsələ "işarəli cəm W ola bilərmi" sualına çevrilir. DP cədvəli bütün mümkün fərqləri saxlayır; mənfi fərqlər üçün indeksi daşların ümumi çəkisi qədər sürüşdürün.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    int n, w;
    cin >> n >> w;
    const int SHIFT = 10000;
    vector<bool> can(2 * SHIFT + 1, false);
    can[SHIFT] = true;                 // fərq 0
    for (int i = 0; i < n; i++) {
        int x;
        cin >> x;
        vector<bool> next = can;
        for (int d = 0; d <= 2 * SHIFT; d++) {
            if (!can[d]) continue;
            if (d + x <= 2 * SHIFT) next[d + x] = true;
            if (d - x >= 0) next[d - x] = true;
        }
        can = next;
    }
    cout << (can[SHIFT + w] ? "BELE" : "XEYR") << "\n";
}'
    FROM topic t WHERE t.slug = 'week13' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('0/1 çanta'), ('DP')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'İki nənənin resepti', 'MID',
'İki nənə eyni şorbanı bişirir, amma hər birinin öz resepti var: addımların ardıcıllığı hərflərlə yazılıb. Aşpaz Fidan heç bir nənəni incitmək istəmir. O, bir ümumi resept yazmaq istəyir ki, artıq addımları atanda oradan həm birinci, həm də ikinci nənənin resepti olduğu sıra ilə alınsın.

Belə ümumi reseptdə ən azı neçə addım olmalıdır?',
'İki sətir: hər birində kiçik latın hərflərindən ibarət bir resept (uzunluq 1-dən 2000-ə qədər).',
'Ən qısa ümumi reseptin uzunluğu.',
'dqsb
qdsb',
'5',
'Hər iki reseptdə eyni sıra ilə gələn addımları bir dəfə yazmaq kifayətdir. Qənaət edilən addımların ən böyük sayı ortaq alt-ardıcıllığın (LCS) uzunluğudur, cavab isə n + m − LCS olur.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    string a, b;
    cin >> a >> b;
    int n = a.size(), m = b.size();
    vector<vector<int>> lcs(n + 1, vector<int>(m + 1, 0));
    for (int i = 1; i <= n; i++)
        for (int j = 1; j <= m; j++) {
            if (a[i - 1] == b[j - 1]) lcs[i][j] = lcs[i - 1][j - 1] + 1;
            else lcs[i][j] = max(lcs[i - 1][j], lcs[i][j - 1]);
        }
    cout << n + m - lcs[n][m] << "\n";
}'
    FROM topic t WHERE t.slug = 'week13' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('LCS'), ('DP')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Xəzinə və sehrli toz', 'MID',
'Ələddin mağarada N xəzinə tapır. Hər birinin çəkisi və qiyməti var, çuvalı isə ən çoxu W kiloqram götürür. Cibində bir çimdik sehrli toz qalıb: onu yalnız bir əşyaya səpmək olar və həmin əşyanın çəkisi iki dəfə azalır (kəsr alınanda aşağı yuvarlaqlaşır). Qiyməti dəyişmir.

Ələddin mağaradan ən çoxu nə qədər qiymətə malik xəzinə çıxara bilər?',
'Birinci sətirdə N və W (1 ≤ N ≤ 100, 1 ≤ W ≤ 10000). Sonrakı N sətrin hər birində əşyanın çəkisi (1-dən 10000-ə qədər) və qiyməti (1-dən 10^6-ya qədər).',
'Çıxarıla bilən xəzinənin ən böyük ümumi qiyməti.',
'3 10
12 100
4 30
5 40',
'130',
'Adi 0/1 çantanın halına bir işarə əlavə edin: toz istifadə olunub, ya yox. dp[0][w] tozsuz, dp[1][w] tozlu ən yaxşı qiymətdir. Hər əşya üçün keçidlər: götürmə, adi çəki ilə götür, yaxud toz hələ varsa yarı çəki ilə götür.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    int n, W;
    cin >> n >> W;
    vector<long long> plain(W + 1, 0), dusted(W + 1, 0);
    for (int i = 0; i < n; i++) {
        int w;
        long long price;
        cin >> w >> price;
        int half = w / 2;
        for (int c = W; c >= 0; c--) {
            if (c >= w) dusted[c] = max(dusted[c], dusted[c - w] + price);
            if (c >= half) dusted[c] = max(dusted[c], plain[c - half] + price);
            if (c >= w) plain[c] = max(plain[c], plain[c - w] + price);
        }
    }
    cout << max(plain[W], dusted[W]) << "\n";
}'
    FROM topic t WHERE t.slug = 'week13' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('0/1 çanta'), ('DP')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'İki vedrə və bulaq', 'MID',
'Bulağın başında Rövşənin iki vedrəsi var: biri A litr, o biri B litr tutur. Vedrələrdə heç bir işarə yoxdur, ona görə Rövşən yalnız üç iş görə bilir: vedrəni ağzınacan doldurmaq, vedrəni tamam boşaltmaq, birindən o birinə su tökmək (ya birinci boşalana, ya da ikinci dolana qədər).

Vedrələr əvvəldə boşdur. Vedrələrin birində düz C litr su olması üçün ən azı neçə hərəkət lazımdır?',
'Bir sətirdə üç tam ədəd A, B və C (1 ≤ A, B ≤ 500, 0 ≤ C ≤ 500).',
'Hərəkətlərin ən az sayı. Mümkün deyilsə, -1.',
'3 5 4',
'6',
'Burada qraf açıq verilməyib: təpələr (birinci vedrədəki su, ikinci vedrədəki su) cütləridir, kənarlar isə hərəkətlər. (0, 0) halından BFS başladın, vedrələrdən birində C litr olan ilk hal cavabı verir.',
'#include <bits/stdc++.h>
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
}'
    FROM topic t WHERE t.slug = 'week14' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('BFS'), ('hallar qrafı')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Tətil xəbəri', 'MID',
'Sabah məktəb bağlıdır! Bu xəbəri axşam K şagird eyni anda öyrənir. Hər dəqiqə xəbəri bilən hər kəs onu bütün dostlarına yazır və onlar növbəti dəqiqədən özləri də yaymağa başlayırlar.

Sinifdəki dostluqlar məlumdur. Neçə dəqiqədən sonra hamı xəbəri biləcək?',
'Birinci sətirdə şagirdlərin sayı N, dostluqların sayı M və K (1 ≤ N ≤ 100000, 0 ≤ M ≤ 200000, 1 ≤ K ≤ N). İkinci sətirdə xəbəri əvvəldən bilən K fərqli şagirdin nömrəsi. Sonrakı M sətrin hər birində iki dostun nömrəsi.',
'Hamının xəbəri bilməsi üçün lazım olan dəqiqələrin sayı. Kimsə xəbəri heç vaxt eşitməyəcəksə, -1.',
'6 5 2
1 6
1 2
2 3
3 4
4 5
5 6',
'2',
'Hər başlanğıc şagird üçün ayrıca BFS lazım deyil. Hamısını məsafə 0 ilə eyni anda növbəyə qoyun: BFS hər şagirdə ən yaxın mənbədən çatan vaxtı tapır. Cavab ən böyük məsafədir, ziyarət olunmayan qalıbsa -1.',
'#include <bits/stdc++.h>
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
}'
    FROM topic t WHERE t.slug = 'week14' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('BFS'), ('çoxmənbəli BFS')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Şahmatdan qaçan at', 'MID',
'Gecə yarısı şahmat taxtasındakı at canlanır və sevdiyi xanaya qaçmaq qərarına gəlir. Amma o yalnız öyrəşdiyi kimi hərəkət edə bilir: bir istiqamətdə iki, ona perpendikulyar istiqamətdə bir xana.

Taxta N × N ölçüsündədir və at ondan kənara çıxa bilməz. Sevdiyi xanaya ən azı neçə gedişə çatar?',
'Birinci sətirdə N (1 ≤ N ≤ 500). İkinci sətirdə atın durduğu xananın sətri və sütunu, üçüncü sətirdə sevdiyi xananın sətri və sütunu (1-dən N-ə qədər).',
'Gedişlərin ən az sayı. Çatmaq mümkün deyilsə, -1.',
'8
1 1
8 8',
'6',
'Hər xana qrafın təpəsidir, atın mümkün 8 gedişi isə kənarlardır. Başlanğıc xanadan BFS edin. Kiçik taxtalarda bəzi xanalara heç vaxt çatmaq olmur.',
'#include <bits/stdc++.h>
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
}'
    FROM topic t WHERE t.slug = 'week14' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('BFS'), ('şahmat')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Qarışan paltolar', 'MID',
'Teatrın qarderobunda işıq sönür və N tamaşaçının paltoları tamam qarışır: indi i-ci tamaşaçının əlində A[i]-ci tamaşaçının paltosu var. Hər kəsə öz paltosu lazımdır. Bir dəyişmədə istənilən iki tamaşaçı əllərindəki paltoları bir-birinə verir.

Hamının öz paltosunu alması üçün ən azı neçə dəyişmə lazımdır?',
'Birinci sətirdə N (1 ≤ N ≤ 100000). İkinci sətirdə 1-dən N-ə qədər fərqli ədədlər: A[1], A[2], ..., A[N].',
'Dəyişmələrin ən az sayı.',
'5
2 3 1 5 4',
'3',
'i-dən A[i]-yə ox çəkin: qraf ayrı-ayrı dövrlərə bölünür. Uzunluğu L olan dövrü düzəltmək üçün L − 1 dəyişmə lazımdır, çünki bir dəyişmə dövrlərin sayını ən çoxu bir artırır. Cavab N − (dövrlərin sayı).',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    vector<int> a(n + 1);
    for (int i = 1; i <= n; i++) cin >> a[i];

    vector<bool> visited(n + 1, false);
    int cycles = 0;
    for (int i = 1; i <= n; i++) {
        if (visited[i]) continue;
        cycles++;
        for (int v = i; !visited[v]; v = a[v]) visited[v] = true;
    }
    cout << n - cycles << "\n";
}'
    FROM topic t WHERE t.slug = 'week15' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('DFS'), ('dövr'), ('permutasiya')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Küsülülər və iki avtobus', 'MID',
'Məktəb N şagirdi iki avtobusla gəzintiyə aparır. Amma bəzi şagirdlər küsülüdür və onları eyni avtobusa mindirmək olmaz. Birinci avtobusda kondisioner var, ona görə direktor oraya mümkün qədər çox şagird mindirmək istəyir. Avtobuslar istənilən sayda şagird tutur və boş da qala bilər.

Birinci avtobusa ən çoxu neçə şagird minə bilər?',
'Birinci sətirdə N və küsülü cütlərin sayı M (1 ≤ N ≤ 100000, 0 ≤ M ≤ 200000). Sonrakı M sətrin hər birində küsülü iki fərqli şagirdin nömrəsi.',
'Birinci avtobusdakı şagirdlərin ən böyük sayı. Şagirdləri iki avtobusa bölmək mümkün deyilsə, -1.',
'5 3
1 2
1 3
4 5',
'3',
'Küsülülük qrafının hər komponentini iki rəngə boyayın. Bir komponent daxilində bölgü birqiymətlidir, yalnız rəngləri dəyişmək olar. Ona görə hər komponentdən çoxluq təşkil edən rəngi birinci avtobusa göndərin. Eyni rəngli iki küsülü tapılsa, cavab -1-dir.',
'#include <bits/stdc++.h>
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
}'
    FROM topic t WHERE t.slug = 'week15' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('DFS'), ('iki hissəli qraf')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Göl, yoxsa dəniz?', 'MID',
'Kosmonavt adanın fotosunu çəkib. Şəkil N × M xanadan ibarətdir: ~ su, # qurudur. Tərəfi ortaq olan su xanaları eyni su hövzəsinə aiddir. Coğrafiya müəlliminin qaydası sadədir: hövzə şəklin kənarına çatırsa, o, dənizin bir hissəsidir. Hər tərəfdən quru ilə əhatə olunubsa, göldür.

Şəkildə neçə göl var?',
'Birinci sətirdə N və M (1 ≤ N, M ≤ 500). Sonrakı N sətrin hər birində ~ və # simvollarından ibarət M uzunluqlu sətir.',
'Göllərin sayı.',
'5 6
######
#~##~~
#~####
###~##
######',
'2',
'Hər ziyarət olunmamış su xanasından DFS başladın və yol boyu hövzənin kənar xanaya toxunub-toxunmadığını yadda saxlayın. Toxunmayan hövzələri sayın. Hövzənin bir xanası kənardadırsa, bütün hövzə dənizdir.',
'#include <bits/stdc++.h>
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
            if (g[i][j] != ''~'') continue;
            bool sea = false;
            stack<pair<int,int>> st;    // rekursiyasız DFS
            st.push({i, j});
            g[i][j] = ''#'';
            while (!st.empty()) {
                int r = st.top().first, c = st.top().second;
                st.pop();
                if (r == 0 || c == 0 || r == n - 1 || c == m - 1) sea = true;
                for (int k = 0; k < 4; k++) {
                    int x = r + dr[k], y = c + dc[k];
                    if (x < 0 || y < 0 || x >= n || y >= m || g[x][y] != ''~'') continue;
                    g[x][y] = ''#'';
                    st.push({x, y});
                }
            }
            if (!sea) lakes++;
        }
    cout << lakes << "\n";
}'
    FROM topic t WHERE t.slug = 'week15' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('DFS'), ('grid')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Buz üzərində gümüş medal', 'EASY',
'Buz üzərində qəribə yarış keçirilir: hakimlər mənfi bal da verə bilər. Ən yüksək balı toplayan hər kəs qızıl medal alır (belələri bir neçə nəfər ola bilər). Gümüş medal isə qızıldan sonrakı ən yüksək fərqli bala verilir.

Gümüş medal üçün neçə bal lazım olub? Ola da bilər ki, gümüş medalı alan heç kim yoxdur.',
'Birinci sətirdə iştirakçıların sayı N (1 ≤ N ≤ 100000). İkinci sətirdə N tam ədəd: ballar (−10^9-dan 10^9-a qədər).',
'Gümüş medalın balı. Belə iştirakçı yoxdursa, "YOXDUR".',
'5
-3 -1 -7 -1 -3',
'-3',
'Üç tələ var: bütün ballar mənfi ola bilər (maksimumu 0-dan başlamaq olmaz), ən yüksək bal təkrarlana bilər (sadəcə sıralamada ikincini götürmək səhvdir) və bütün ballar eyni ola bilər. Tapılıb-tapılmadığını ayrıca dəyişəndə saxlayın.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    vector<long long> a(n);
    for (auto &x : a) cin >> x;
    long long gold = *max_element(a.begin(), a.end());

    bool found = false;
    long long silver = 0;
    for (long long x : a)
        if (x != gold && (!found || x > silver)) {
            silver = x;
            found = true;
        }
    if (found) cout << silver << "\n";
    else cout << "YOXDUR\n";
}'
    FROM topic t WHERE t.slug = 'week16' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('sərhəd halı'), ('mənfi ədədlər')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'İki sehrli daş', 'MID',
'Sehrbazın sandığında N daş var və hər daşda bir ədəd yazılıb. İki daşı bir-birinə vuranda qığılcım çıxır və qığılcımın gücü daşlardakı ədədlərin hasilinə bərabərdir. Bəzi daşlar qaranlıqdır, onlarda mənfi ədəd yazılıb. Qəribədir, amma iki qaranlıq daş çox parlaq qığılcım verə bilir.

Sehrbaz düz iki daş seçməlidir. Ən güclü qığılcımın gücü nə qədər olar?',
'Birinci sətirdə N (2 ≤ N ≤ 100000). İkinci sətirdə N tam ədəd: daşlardakı ədədlər (−10^9-dan 10^9-a qədər).',
'İki fərqli daşın hasilinin ən böyük qiyməti.',
'5
4 -10 3 -9 5',
'90',
'Ən böyük hasil ya iki ən böyük, ya da iki ən kiçik (ən mənfi) ədəddən alınır, hər ikisini yoxlayın. Cavab mənfi də ola bilər, ona görə başlanğıc qiyməti 0 götürməyin. Hasil 10^18-ə çatır, int kifayət etmir.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    vector<long long> a(n);
    for (auto &x : a) cin >> x;
    sort(a.begin(), a.end());
    cout << max(a[0] * a[1], a[n - 2] * a[n - 1]) << "\n";
}'
    FROM topic t WHERE t.slug = 'week16' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('sərhəd halı'), ('overflow')) AS v(tag);

WITH added AS (
    INSERT INTO problem (topic_id, order_index, subgroup_label, title, difficulty, statement, input_spec, output_spec,
                         example_input, example_output, approach, reference_solution)
    SELECT t.id, (SELECT max(order_index) + 1 FROM problem WHERE topic_id = t.id), NULL, 'Hasarın dirəkləri', 'MID',
'Fermer hasar çəkir və dirəklərin arasındakı məsafə D metrdən çox olmamalıdır, yoxsa qoyunlar qaçar. İki sifariş var. Birinci növ hasar düzdür: uzunluğu L metrdir və hər iki ucunda mütləq dirək olmalıdır. İkinci növ hasar isə dairəvidir: çevrəsinin uzunluğu L metrdir və ucu yoxdur, amma ən azı bir dirək lazımdır.

Fermerə ən azı neçə dirək lazımdır?',
'Bir sətirdə üç tam ədəd: hasarın növü T (1 düz, 2 dairəvi), L və D (1 ≤ L, D ≤ 10^18).',
'Dirəklərin ən az sayı.',
'1 10 5',
'3',
'Aralıqların sayı yuxarı yuvarlaqlaşdırılmış L / D-dir. Düz hasarda dirəklər aralıqlardan bir ədəd çoxdur, dairəvi hasarda isə sayları bərabərdir. (L + D − 1) / D yazanda L + D 2 · 10^18-ə çatır: bu long long-a sığır, int-ə isə yox.',
'#include <bits/stdc++.h>
using namespace std;

int main(){
    long long t, len, d;
    cin >> t >> len >> d;
    long long gaps = (len + d - 1) / d;
    cout << (t == 1 ? gaps + 1 : gaps) << "\n";
}'
    FROM topic t WHERE t.slug = 'week16' AND EXISTS (SELECT 1 FROM problem WHERE topic_id = t.id)
    RETURNING id)
INSERT INTO problem_tags (problem_id, tag) SELECT added.id, v.tag FROM added, (VALUES ('hekayə'), ('off-by-one'), ('şərt')) AS v(tag);
