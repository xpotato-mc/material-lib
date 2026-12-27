# Material Lib

Minecraft やローダーに依存しない Java 21 用の物性ライブラリ。Maven 座標 `dev.xpotato.mc:materials:0.1.3-dev` を使う。

- `./gradlew publish` で build/maven へバイナリとソースを発行する。
- `./gradlew -p examples/consumer run` で単独利用を確認する。
- [Principia Core](https://github.com/xpotato-mc/principia-core) は指定版を同梱する。両方を mods に置かない。

## 参照物性

Java 21 から `ReferenceCatalog.catalog()` で共有の不変カタログを取得できる。初回アクセスで一度だけ生成し、外部通信は行わない。

```java
import dev.xpotato.mc.materials.ReferenceCatalog;

var catalog = ReferenceCatalog.catalog();
var density = catalog.lookup("mat:cu_reference", "mat:density").orElseThrow();
var url = ReferenceCatalog.sourceUrl(density.source()).orElseThrow();
```

改訂2では単体16種の密度と融点を収録する。例えば、亜鉛単体の密度は `mat:zn_reference` で参照する。亜鉛鉱石には脈石や空隙が含まれ得るため、この値をそのまま適用しない。

## 採用範囲

- `mat:density` は室温の固体の密度。条件 ID は `mat:solid_room_temperature`。出典の g/cm³ に 1,000 を乗じて `kg/m3` に換算する。室温の数値は固定しない。
- `mat:melting_point` は単体の固液相転移温度。条件 ID は `mat:element_phase_transition`。出典のケルビン値を `K` として収録する。圧力の記載がないので、加圧・減圧時の値は推定しない。
- 規格は参照用。合金、鉱石、粉体や鋳造品、ゲーム内ブロックへの自動割当は行わない。1ブロックの寸法から金属の充填率やアイテム質量は決まらない。
- 抵抗率や紙の筆記適性などの未登録値は空の Optional を返す。試験用の合成値を補完に使わない。

## 出典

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
