# Material Lib

[日本語の物性一覧](docs/materials.md) · [CSV](docs/materials.csv) · [Java API](#api) · [両ローダーの配布JAR](https://github.com/xpotato-mc/material-lib/releases/tag/v0.2.0) · [公開前監査](docs/audit-0.2.0.md)

Minecraft の MOD と Java 21 のアプリケーションから、共通の物性値を参照できます。カタログ改訂5（0.3.0-dev.2）は92規格・308件です。各値には単位、条件、出典が付いています。

**開発版では Core 0.1.13 と併用できません。** 以下は正式版の導入手順です。

## Minecraft 1.21.1 への導入

[公式リリース](https://github.com/xpotato-mc/material-lib/releases/tag/v0.2.0) から使用中のローダーの JAR を **1本だけ** 取得し、サーバーとクライアントの mods に入れます。Material Lib 自体には Core も Fabric API も不要です。地形やアイテムは追加しません。

| ローダー | 配布ファイル |
|---|---|
| NeoForge 21.1.268 | `material-lib-neoforge-1.21.1-0.2.0.jar` |
| Fabric Loader 0.16.0 以上 | `material-lib-fabric-1.21.1-0.2.0.jar` |

MOD ID は `material_lib`。純Java用の materials JAR は mods に入れません。[Core 0.1.13](https://github.com/xpotato-mc/principia-core/releases/tag/v0.1.13) には同じローダーの Material Lib が必須です。Core 0.1.12 以前は旧ライブラリを内蔵しているため併用できません。

Pacing 0.1.0 と Insight 0.1.5 も併用する場合は Fabric Loader 0.19.5 と Fabric API 0.116.7+1.21.1 を推奨します。開発版 Core の依存指定は正式版と異なります。

## 利用条件

[LICENSE](LICENSE) が適用されます。未改変の公式リリース JAR は、元のファイル名と権利表示を維持し、パックの説明かクレジットに以下を記載すると、他 MOD と遊べる MOD パックに同梱できます。

> Material Lib by Xpotato1024
> https://github.com/xpotato-mc/material-lib

単体のミラー配布、改変版の配布、自作 JAR への再梱包は許可の対象外です。外部依存として使い、利用者には公式配布先を案内してください。CSV やソースコードの再配布を MOD パック例外に含めていません。

## API

Java 21 を使用します。ローカル Maven 座標は `dev.xpotato.mc:materials:0.3.0-dev.2` です。公開 Maven サーバーはありません。開発時は `./gradlew publish` の出力先を Maven リポジトリに指定するか、使用するローダーの配布 JAR をコンパイル時の依存に追加してください。自作 MOD にクラスを同梱せず、実行時には Material Lib を必須依存に指定します。

```java
import dev.xpotato.mc.materials.Materials;
import dev.xpotato.mc.materials.Materials.Property;

// メソッド内で使用
var ids = Materials.ids();
var withConductivity = Materials.with(Property.THERMAL_CONDUCTIVITY);
var copper = Materials.lookup("mat:cu_reference", Property.DENSITY);
copper.ifPresent(v -> System.out.println(v.number() + " " + v.unit()));
```

| 呼び出し | 結果 |
|---|---|
| `Materials.ids()` | 規格IDの昇順リスト。変更不可 |
| `Materials.with(property)` | 指定した物性が収録されている規格ID |
| `Materials.lookup(id, property)` | 数値、単位、条件、出典IDを持つ `Optional<Catalog.Value>`。未登録なら空 |
| `ReferenceCatalog.sourceUrl(sourceId)` | 出典のURL |
| `ReferenceCatalog.catalog().specs()` | 素材IDと全物性を規格ごとに参照できるマップ |

Property は DENSITY（密度）、MELTING_POINT（融点）、SPECIFIC_HEAT（比熱）、THERMAL_CONDUCTIVITY（熱伝導率）、ELASTIC_MODULUS（弾性率）など19種類です。未収録値はゼロに変換しません。Minecraft のアイテムから規格を判定する処理は Core が担当します。

`./gradlew classes` の後に `java -cp build/classes/java/main tools/Export.java` を実行すると、同じデータから一覧と CSV を再生成できます。

## 改訂5の追加物性

- 39種の鉱物は Handbook of Mineralogy の計算結晶密度とモース硬度の下限・上限を収録。単一の値は両端を同じにしています。硬度は順序尺度です。白雲母は方向別の両端、軟マンガン鉱は結晶の値です。
- 方鉛鉱・閃亜鉛鉱・黄銅鉱・針銀鉱・黄鉄鉱の理想組成の金属質量分率はそれぞれ Pb・Zn・Cu・Ag・Fe です。鉱石の実際の品位と回収率は別途必要です。
- 8金属の抵抗率は OpenStax 表9.1 の 20 °C、単位は Ω·m。木材7種の[収縮率](https://www.wood-database.com/wood-articles/dimensional-shrinkage/)は生材から全乾までの半径方向と接線方向の比率です。含水率を使った線形補間は行いません。
- 石灰華は製品資料の範囲を保持し、圧縮・曲げ強度は Pa、開気孔率は体積比、吸水率は質量比で収録します。単位 1 は 0.08 なら 8% です。
- Timber.fromWetMass(SUGI, 12, 2) の第1引数には Timber.Species.SUGI を渡します。全質量12 kg、乾量基準200%なら乾燥質量4 kgと水8 kgです。wetFraction() は湿量基準で 2/3 になります。

## 参照物性

Java 21 から `ReferenceCatalog.catalog()` で共有の不変カタログを取得できる。初回アクセスで一度だけ生成し、外部通信は行わない。

```java
import dev.xpotato.mc.materials.ReferenceCatalog;

var catalog = ReferenceCatalog.catalog();
var density = catalog.lookup("mat:cu_reference", "mat:density").orElseThrow();
var url = ReferenceCatalog.sourceUrl(density.source()).orElseThrow();
```

改訂5では単体28種の密度・融点・比熱を収録し、天然材料17規格を追加した。比熱のみ収録した場合、熱伝導率と組で返す ThermalProperties.reference は空になる。例えば、亜鉛単体の密度は `mat:zn_reference` で参照する。亜鉛鉱石には脈石や空隙が含まれ得るため、この値をそのまま適用しない。

## 熱物性

```java
import dev.xpotato.mc.materials.ThermalProperties;

var copper = ThermalProperties.reference("mat:cu_reference").orElseThrow();
double capacity = copper.heatCapacityJPerK(2.0);       // 2 kg の銅で 770 J/K
double resistance = copper.resistanceKPerW(.01, .1); // 厚さ 1 cm、面積 0.1 m²、単位 K/W
```

熱容量は質量と定圧比熱の積、熱抵抗は均質な平板の厚さを熱伝導率と面積の積で割った値。引数と結果は有限の正の値に限る。相変化・対流・放射・接触抵抗を含まない。300 K の定数を異なる温度で使う場合は呼び出し側の近似となる。未登録の規格は空の Optional を返す。

[Moran ほか、表 A-19](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36) の資料値を使用。出典 ID は `moran:table_a19`。定圧比熱 `mat:specific_heat` は kJ/(kg·K) から J/(kg·K) に換算し、熱伝導率 `mat:thermal_conductivity` は W/(m·K) で収録する。ゲーム用の推定値は含まない。

| 300 K の条件 ID | 参照規格（各名称に `mat:` と `_reference` を付ける） |
|---|---|
| `mat:solid_300k` | al、cu、fe、pb、ag、sn、granite、sand、soil、plate_glass、common_brick、limestone、softwood（モミ・マツ） |
| `mat:saturated_liquid_300k` | saturated_water（飽和水） |

## 採用範囲

- 表 A-19 にある金属6種の比熱を維持し、他の単体は RSC の温度指定のない比熱を使う。金属のヤング率と木材の曲げ弾性率は GPa から Pa に換算した。鉄やニッケルのように状態で値が分かれる場合は未収録。
- 木材は The Wood Database の平均乾燥密度、ウバメガシ・カヤ・アカマツは気乾比重 × 1,000、カポックは気乾時の 18 lb/ft³ を換算。イロハモミジは i-Tree 表28、カサアカシアは粒子試料。含水率や試料の違いがあり、生木や樹皮込みの原木の密度には使えない。Timber で水分と乾燥質量を別に扱う。
- ハンノキ属・カラマツ属・ユーカリ属には、それぞれレッドアルダー・ヨーロッパカラマツ・ジャラの例を収録。属全体の平均ではない。
- 火山角礫岩はジュンガル盆地の複合値。スカルンは灰鉄輝石とイルバ石を含む試料の 3.3–3.5 g/cm³、石灰華は見掛け密度 2,100–2,600 kg/m³ の範囲中央を使用。珪質の温泉沈殿物には適用しない。個々の出典と条件は [CSV](docs/materials.csv) を参照。

- 単体28種の `mat:density` は室温の固体の密度。条件 ID は `mat:solid_room_temperature`。出典の g/cm³ に 1,000 を乗じて `kg/m3` に換算する。室温の数値は固定しない。
- 追加8規格の密度は表 A-19 の 300 K における値を `kg/m3` で収録。金属の密度は既存の RSC 値を維持する。
- `mat:melting_point` は単体の固液相転移温度。条件 ID は `mat:element_phase_transition`。出典のケルビン値を `K` として収録する。圧力の記載がないので、加圧・減圧時の値は推定しない。
- 規格は参照用。合金、鉱石、粉体や鋳造品、ゲーム内ブロックへの自動割当は行わない。1ブロックの寸法から金属の充填率やアイテム質量は決まらない。
- 抵抗率や紙の筆記適性などの未登録値は空の Optional を返す。試験用の合成値を補完に使わない。

## 単体の密度・融点の出典

Royal Society of Chemistry の Periodic Table 各元素ページの Fact box などを参照。いずれも資料値。出典 ID から該当ページを取得できる。

| 規格 ID | 素材 ID | 出典 ID |
|---|---|---|
| mat:mg_reference | mat:magnesium | [rsc:magnesium](https://periodic-table.rsc.org/element/12/magnesium) |
| mat:al_reference | mat:aluminium | [rsc:aluminium](https://periodic-table.rsc.org/element/13/aluminium) |
| mat:si_reference | mat:silicon | [rsc:silicon](https://periodic-table.rsc.org/element/14/silicon) |
| mat:ti_reference | mat:titanium | [rsc:titanium](https://periodic-table.rsc.org/element/22/titanium) |
| mat:cr_reference | mat:chromium | [rsc:chromium](https://periodic-table.rsc.org/element/24/chromium) |
| mat:mn_reference | mat:manganese | [rsc:manganese](https://periodic-table.rsc.org/element/25/manganese) |
| mat:fe_reference | mat:iron | [rsc:iron](https://periodic-table.rsc.org/element/26/iron) |
| mat:co_reference | mat:cobalt | [rsc:cobalt](https://periodic-table.rsc.org/element/27/cobalt) |
| mat:ni_reference | mat:nickel | [rsc:nickel](https://periodic-table.rsc.org/element/28/nickel) |
| mat:cu_reference | mat:copper | [rsc:copper](https://periodic-table.rsc.org/element/29/copper) |
| mat:zn_reference | mat:zinc | [rsc:zinc](https://periodic-table.rsc.org/element/30/zinc) |
| mat:ag_reference | mat:silver | [rsc:silver](https://periodic-table.rsc.org/element/47/silver) |
| mat:sn_reference | mat:tin | [rsc:tin](https://periodic-table.rsc.org/element/50/tin) |
| mat:w_reference | mat:tungsten | [rsc:tungsten](https://periodic-table.rsc.org/element/74/tungsten) |
| mat:au_reference | mat:gold | [rsc:gold](https://periodic-table.rsc.org/element/79/gold) |
| mat:pb_reference | mat:lead | [rsc:lead](https://periodic-table.rsc.org/element/82/lead) |
| mat:li_reference | mat:lithium | [rsc:lithium](https://periodic-table.rsc.org/element/3/lithium) |
| mat:mo_reference | mat:molybdenum | [rsc:molybdenum](https://periodic-table.rsc.org/element/42/molybdenum) |
| mat:pt_reference | mat:platinum | [rsc:platinum](https://periodic-table.rsc.org/element/78/platinum) |
| mat:u_reference | mat:uranium | [rsc:uranium](https://periodic-table.rsc.org/element/92/uranium) |
| mat:zr_reference | mat:zirconium | [rsc:zirconium](https://periodic-table.rsc.org/element/40/zirconium) |
| mat:be_reference | mat:beryllium | [rsc:beryllium](https://periodic-table.rsc.org/element/4/beryllium) |
| mat:v_reference | mat:vanadium | [rsc:vanadium](https://periodic-table.rsc.org/element/23/vanadium) |
| mat:nd_reference | mat:neodymium | [rsc:neodymium](https://periodic-table.rsc.org/element/60/neodymium) |
| mat:y_reference | mat:yttrium | [rsc:yttrium](https://periodic-table.rsc.org/element/39/yttrium) |
| mat:pd_reference | mat:palladium | [rsc:palladium](https://periodic-table.rsc.org/element/46/palladium) |
| mat:ta_reference | mat:tantalum | [rsc:tantalum](https://periodic-table.rsc.org/element/73/tantalum) |
| mat:nb_reference | mat:niobium | [rsc:niobium](https://periodic-table.rsc.org/element/41/niobium) |

## ビルドと検証

JDK 21 と Python 3.11 以上を用意します。Windows では ./gradlew を gradlew.bat に置き換えます。

```sh
./gradlew clean build publish
./gradlew -p examples/consumer run
python3 tools/check_mods.py
java -cp build/classes/java/main tools/Export.java
git diff --exit-code -- docs
```

配布用は build/mods、ローカル Maven は build/maven に出力されます。Java 単体での [実行例](examples/consumer/src/main/java/example/Consumer.java) と [依存設定](examples/consumer/build.gradle) を参照してください。

リポジトリ直下で `./gradlew clean check` を実行する。値、単位、条件、出典、未登録値、共有データの不変性を検証する。データ変更時はカタログ改訂番号と試験を更新する。別カタログへの切替時は呼び出し側で計画を破棄する。改訂番号はカタログごとに管理される。

## 空気密度

`Air.densityKgPerM3(kelvin, pressurePa, vapourPa)` は乾燥空気と水蒸気を理想気体として扱う。第3引数は水蒸気の分圧（Pa）。相対湿度やバイオームの乾湿を直接渡さない。真空や未対応の次元は呼び出し側で分ける。有効範囲は絶対温度が正、0 ≤ 水蒸気分圧 < 全圧です。非有限値も拒否します。

## 食材の収支

`FoodPortion.rawCarrot(0.1)` は皮つきの生ニンジンの可食部100 g。参照値は[文部科学省 06212](https://fooddb.mext.go.jp/details/details.pl?ITEM_NO=6_06212_8&MODE=0)。質量は kg、食品エネルギーは J、食物繊維は炭水化物に含む。ゲーム内の1個の質量は指定しない。水だけを50 g除いた場合、残る50 gに水39.1 gと食品エネルギー149 kJが含まれる。搾汁や加熱による栄養損失はモデルの対象外。

### 木材と河川の断面

Timber は乾燥質量と水分質量を kg で受け取り、湿量基準の水分割合を計算する。樹種はバニラのオーク、Strata の14樹種、不明を区別する。製炭設備が完了させた工程を渡すと普通の木炭、黒炭、白炭を判定する。ウバメガシで水分割合15%以下なら白炭の上質候補とする仮のゲーム設定。実際の製炭条件や品質規格ではない。窯の進行管理は設備側で行う。

FlowSection は流水断面積と流量から断面平均流速を m/s で返す。流向や設備ごとの取水配分は呼び出し側の責務。
