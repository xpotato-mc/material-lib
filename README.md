# Material Lib

[日本語の物性一覧](docs/materials.md) · [CSV](docs/materials.csv) · [Java API](#api) · [両ローダーの配布JAR](https://github.com/xpotato-mc/material-lib/releases/tag/v0.2.0-dev.2)

Minecraft やローダーに依存しない Java 21 用の物性ライブラリ。Maven 座標 `dev.xpotato.mc:materials:0.2.0-dev.2` を使う。

- `./gradlew publish` で build/maven へバイナリとソースを発行する。
- `./gradlew -p examples/consumer run` で単独利用を確認する。

## Minecraft 1.21.1

Java 21 で `./gradlew build` を実行し、`build/mods` のうちローダーに合う1本を mods に入れます。配布前に `python3 tools/check_mods.py` で両方の内容を検査します。

| ローダー | 配布ファイル |
|---|---|
| NeoForge 21.1.268 | `material-lib-neoforge-1.21.1-0.2.0-dev.2.jar` |
| Fabric Loader 0.16.14 | `material-lib-fabric-1.21.1-0.2.0-dev.2.jar` |

MOD ID は `material_lib`。単独で利用でき、鉱石や地形を追加しません。純Java用の materials JAR は mods に入れません。Core 0.1.13-dev.2 には同じローダーの Material Libが必須です。Core 0.1.12 以前は旧ライブラリを内蔵しているため併用できません。

## API

Java 21 で、MOD と同じパッケージを純 Java の計算にも利用できます。公開 Maven サーバーはありません。開発時は `./gradlew publish` の出力先を Maven リポジトリに指定するか、使用するローダーの配布 JAR をコンパイル時の依存に追加してください。自作 MOD にクラスを同梱せず、実行時には Material Lib を必須依存に指定します。

```java
import dev.xpotato.mc.materials.Materials;
import dev.xpotato.mc.materials.Materials.Property;

// メソッド内で使用
var ids = Materials.ids();
var conductors = Materials.with(Property.THERMAL_CONDUCTIVITY);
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

Property は DENSITY（密度）、MELTING_POINT（融点）、SPECIFIC_HEAT（比熱）、THERMAL_CONDUCTIVITY（熱伝導率）の4種類です。未収録値はゼロに変換しません。Minecraft のアイテムから規格を判定する処理は Core が担当します。

`./gradlew classes` の後に `java -cp build/classes/java/main tools/Export.java` を実行すると、同じデータから一覧と CSV を再生成できます。

## 参照物性

Java 21 から `ReferenceCatalog.catalog()` で共有の不変カタログを取得できる。初回アクセスで一度だけ生成し、外部通信は行わない。

```java
import dev.xpotato.mc.materials.ReferenceCatalog;

var catalog = ReferenceCatalog.catalog();
var density = catalog.lookup("mat:cu_reference", "mat:density").orElseThrow();
var url = ReferenceCatalog.sourceUrl(density.source()).orElseThrow();
```

改訂3では単体16種の密度と融点に加え、うち6種の金属と8種の建材・地質材料・水の熱物性を収録する。例えば、亜鉛単体の密度は `mat:zn_reference` で参照する。亜鉛鉱石には脈石や空隙が含まれ得るため、この値をそのまま適用しない。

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

- 単体16種の `mat:density` は室温の固体の密度。条件 ID は `mat:solid_room_temperature`。出典の g/cm³ に 1,000 を乗じて `kg/m3` に換算する。室温の数値は固定しない。
- 追加8規格の密度は表 A-19 の 300 K における値を `kg/m3` で収録。金属の密度は既存の RSC 値を維持する。
- `mat:melting_point` は単体の固液相転移温度。条件 ID は `mat:element_phase_transition`。出典のケルビン値を `K` として収録する。圧力の記載がないので、加圧・減圧時の値は推定しない。
- 規格は参照用。合金、鉱石、粉体や鋳造品、ゲーム内ブロックへの自動割当は行わない。1ブロックの寸法から金属の充填率やアイテム質量は決まらない。
- 抵抗率や紙の筆記適性などの未登録値は空の Optional を返す。試験用の合成値を補完に使わない。

## 単体の密度・融点の出典

Royal Society of Chemistry の Periodic Table 各元素ページの Fact box を2026年12月27日に参照。いずれも資料値。出典 ID から該当ページを取得できる。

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

## 検証

リポジトリ直下で `./gradlew clean check` を実行する。値、単位、条件、出典、未登録値、共有データの不変性を検証する。データ変更時はカタログ改訂番号と試験を更新する。別カタログへの切替時は呼び出し側で計画を破棄する。改訂番号はカタログごとに管理される。

## 空気密度

`Air.densityKgPerM3(kelvin, pressurePa, vapourPa)` は乾燥空気と水蒸気を理想気体として扱う。第3引数は水蒸気の分圧（Pa）。相対湿度やバイオームの乾湿を直接渡さない。真空や未対応の次元は呼び出し側で分ける。[共通の大気モデル](https://github.com/xpotato-mc/design/blob/main/environment/atmosphere.md)

## 食材の収支

`FoodPortion.rawCarrot(0.1)` は皮つきの生ニンジンの可食部100 g。参照値は[文部科学省 06212](https://fooddb.mext.go.jp/details/details.pl?ITEM_NO=6_06212_8&MODE=0)。質量は kg、食品エネルギーは J、食物繊維は炭水化物に含む。ゲーム内の1個の質量は指定しない。水だけを50 g除いた場合、残る50 gに水39.1 gと食品エネルギー149 kJが含まれる。搾汁や加熱による栄養損失はモデルの対象外。

### 木材と河川の断面

Timber は乾燥質量と水分質量を kg で受け取り、湿量基準の水分割合を計算する。樹種はバニラのオーク、ウバメガシ、不明を区別する。製炭設備が完了させた工程を渡すと普通の木炭、黒炭、白炭を判定する。ウバメガシで水分割合15%以下なら白炭の上質候補とする仮のゲーム設定。実際の製炭条件や品質規格ではない。窯の進行管理は設備側で行う。

FlowSection は流水断面積と流量から断面平均流速を m/s で返す。流向や設備ごとの取水配分は呼び出し側の責務。
