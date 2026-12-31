import dev.xpotato.mc.materials.*;
import dev.xpotato.mc.materials.Materials.Property;
import java.nio.file.*;
import java.util.*;

class Export {
    public static void main(String[] args) throws Exception {
        String[] names = "li:リチウム mo:モリブデン pt:白金 u:ウラン zr:ジルコニウム be:ベリリウム v:バナジウム nd:ネオジム y:イットリウム pd:パラジウム ta:タンタル nb:ニオブ sugi:スギ european_beech:ヨーロッパブナ silver_fir:ヨーロッパモミ european_larch:ヨーロッパカラマツ red_alder:レッドアルダー mulberry:クワ属 ginkgo:イチョウ jarrah:ジャラ ubame_oak:ウバメガシ kaya:カヤ japanese_red_pine:アカマツ japanese_maple:イロハモミジ kapok:カポック umbrella_thorn:カサアカシア skarn:スカルン travertine:石灰華 volcanic_breccia:火山角礫岩 ag:銀 al:アルミニウム au:金 co:コバルト cr:クロム cu:銅 fe:鉄 mg:マグネシウム mn:マンガン ni:ニッケル pb:鉛 si:ケイ素 sn:スズ ti:チタン w:タングステン zn:亜鉛 granite:花崗岩 sand:砂 soil:土壌 plate_glass:板ガラス common_brick:普通れんが limestone:石灰岩 softwood:針葉樹材 saturated_water:飽和水".split(" ");
        var labels=new HashMap<String,String>();
        for(String name:names) labels.put("mat:"+name.split(":")[0]+"_reference",name.split(":")[1]);
        var table=new StringBuilder("""
            # Material Lib 物性一覧

            規格IDをそのまま Java API に渡せます。空欄（—）は未収録です。単体金属の値を鉱石や合金に流用しないでください。

            元素の密度は室温、融点は相転移時の値です。表 A-19 は 300 K、RSC の比熱・弾性率は温度指定なし。木材の曲げ弾性率と金属のヤング率は Pa 表記です。木材の含水条件、試料や石材の範囲中央値は[採用範囲](../README.md#採用範囲)と CSV を参照してください。各数値を押すと出典を開きます。

            [全測定値と条件・出典のCSV](materials.csv) ・ [Java API](../README.md#api)

            |素材|規格ID|密度 kg/m³|融点 K|比熱 J/(kg·K)|熱伝導率 W/(m·K)|弾性率 Pa|
            |---|---|---:|---:|---:|---:|---:|
            """);
        var data=new StringBuilder("name_ja,spec,material,property,value,unit,condition,source,url\n");
        int count=0;
        for(var id:Materials.ids()){
            String name=Objects.requireNonNull(labels.get(id),id);
            var spec=ReferenceCatalog.catalog().specs().get(id);
            table.append("|"+name+"|`"+id+"`|");
            for(var key:Property.values()){
                var v=Materials.lookup(id,key).orElse(null);
                if(v==null){table.append("—|");continue;}
                var url=ReferenceCatalog.sourceUrl(v.source()).orElseThrow().toASCIIString();
                var number=v.number().toPlainString();
                table.append("["+number+"]("+url+")|");
                data.append(String.join(",",name,id,spec.material(),key.id(),number,v.unit(),v.condition(),v.source(),url)+"\n");
                count++;
            }
            table.append("\n");
        }
        if(count!=ReferenceCatalog.catalog().specs().values().stream().mapToInt(s->s.properties().size()).sum())
            throw new AssertionError("Unmapped properties");
        Files.writeString(Path.of("docs/materials.md"),table);
        Files.writeString(Path.of("docs/materials.csv"),data);
        System.out.println(Materials.ids().size()+" specs / "+count+" measurements");
    }
}
