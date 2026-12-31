# Material Lib 物性一覧

規格IDをそのまま Java API に渡せます。空欄（—）は未収録です。単体金属の値を鉱石や合金に流用しないでください。

元素の密度は室温、融点は相転移時の値です。比熱・熱伝導率と元素以外の密度は 300 K で、水は飽和液です。各数値を押すと出典を開きます。

[全測定値と条件・出典のCSV](materials.csv) ・ [Java API](../README.md#api)

|素材|規格ID|密度 kg/m³|融点 K|比熱 J/(kg·K)|熱伝導率 W/(m·K)|
|---|---|---:|---:|---:|---:|
|銀|`mat:ag_reference`|[10500](https://periodic-table.rsc.org/element/47/silver)|[1234.93](https://periodic-table.rsc.org/element/47/silver)|[235](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|[429](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|
|アルミニウム|`mat:al_reference`|[2700](https://periodic-table.rsc.org/element/13/aluminium)|[933.473](https://periodic-table.rsc.org/element/13/aluminium)|[903](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|[237](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|
|金|`mat:au_reference`|[19300](https://periodic-table.rsc.org/element/79/gold)|[1337.33](https://periodic-table.rsc.org/element/79/gold)|—|—|
|コバルト|`mat:co_reference`|[8860](https://periodic-table.rsc.org/element/27/cobalt)|[1768](https://periodic-table.rsc.org/element/27/cobalt)|—|—|
|普通れんが|`mat:common_brick_reference`|[1920](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|—|[835](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|[0.72](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|
|クロム|`mat:cr_reference`|[7150](https://periodic-table.rsc.org/element/24/chromium)|[2180](https://periodic-table.rsc.org/element/24/chromium)|—|—|
|銅|`mat:cu_reference`|[8960](https://periodic-table.rsc.org/element/29/copper)|[1357.77](https://periodic-table.rsc.org/element/29/copper)|[385](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|[401](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|
|鉄|`mat:fe_reference`|[7870](https://periodic-table.rsc.org/element/26/iron)|[1811](https://periodic-table.rsc.org/element/26/iron)|[447](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|[80.2](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|
|花崗岩|`mat:granite_reference`|[2630](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|—|[775](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|[2.79](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|
|石灰岩|`mat:limestone_reference`|[2320](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|—|[810](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|[2.15](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|
|マグネシウム|`mat:mg_reference`|[1740](https://periodic-table.rsc.org/element/12/magnesium)|[923](https://periodic-table.rsc.org/element/12/magnesium)|—|—|
|マンガン|`mat:mn_reference`|[7300](https://periodic-table.rsc.org/element/25/manganese)|[1519](https://periodic-table.rsc.org/element/25/manganese)|—|—|
|ニッケル|`mat:ni_reference`|[8900](https://periodic-table.rsc.org/element/28/nickel)|[1728](https://periodic-table.rsc.org/element/28/nickel)|—|—|
|鉛|`mat:pb_reference`|[11300](https://periodic-table.rsc.org/element/82/lead)|[600.612](https://periodic-table.rsc.org/element/82/lead)|[129](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|[35.3](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|
|板ガラス|`mat:plate_glass_reference`|[2500](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|—|[750](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|[1.4](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|
|砂|`mat:sand_reference`|[1520](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|—|[800](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|[0.27](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|
|飽和水|`mat:saturated_water_reference`|[996.5](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|—|[4179](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|[0.613](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|
|ケイ素|`mat:si_reference`|[2329.6](https://periodic-table.rsc.org/element/14/silicon)|[1687](https://periodic-table.rsc.org/element/14/silicon)|—|—|
|スズ|`mat:sn_reference`|[7287](https://periodic-table.rsc.org/element/50/tin)|[505.078](https://periodic-table.rsc.org/element/50/tin)|[227](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|[66.6](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|
|針葉樹材|`mat:softwood_reference`|[510](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|—|[1380](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|[0.12](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|
|土壌|`mat:soil_reference`|[2050](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|—|[1840](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|[0.52](https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36)|
|チタン|`mat:ti_reference`|[4506](https://periodic-table.rsc.org/element/22/titanium)|[1943](https://periodic-table.rsc.org/element/22/titanium)|—|—|
|タングステン|`mat:w_reference`|[19300](https://periodic-table.rsc.org/element/74/tungsten)|[3687](https://periodic-table.rsc.org/element/74/tungsten)|—|—|
|亜鉛|`mat:zn_reference`|[7134](https://periodic-table.rsc.org/element/30/zinc)|[692.677](https://periodic-table.rsc.org/element/30/zinc)|—|—|
