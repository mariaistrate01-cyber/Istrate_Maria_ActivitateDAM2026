package com.example.laborator8;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ListaImaginiActivity extends AppCompatActivity {

    private List<Bitmap> imagini = new ArrayList<>();
    private List<ImaginiDomeniu> lista = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_imagini);

        List<String> linkuriImagini = new ArrayList<>();
        List<String> descrieri = new ArrayList<>();
        List<String> paginiWeb = new ArrayList<>();

        linkuriImagini.add("https://contents.mediadecathlon.com/p3167589/k$58cfcfd7485f01800ddc0af9ca014642/picture.jpg");
        descrieri.add("Adidas Adizero Evo SL");
        paginiWeb.add("https://www.decathlon.ro/p/incaltaminte-de-alergare-adizero-evo-sl-barbati/_/R-p-372979?mc=9026813&c=MARO_BEJ");

        linkuriImagini.add("https://images.asics.com/is/image/asics/1013A213_800_SL_LT_GLB?$sfcc-product$&fmt=jpg");
        descrieri.add("Asics Novablast 5");
        paginiWeb.add("https://www.asics.com/my/en-my/novablast-5/p/1013A213-800.html?srsltid=AYCX9vKynHPJxzNUrDqcUuAVwtyu4Tu1Nm5F1Vmxg2lhjYHkYrcpVvr0");

        linkuriImagini.add("https://dms.deckers.com/hoka/image/upload/t_pdp-slider-large-wp/v1785279165/1176674-SHCL_1.png");
        descrieri.add("Hoka Speedgoat 7 GTX");
        paginiWeb.add("https://www.hoka.com/en/us/mens-trail/speedgoat-7-gtx/1176674.html");

        linkuriImagini.add("https://static.nike.com/a/images/t_PDP_1728_v1/f_auto,q_auto:eco,c_scale,w_300,u_9ddf04c7-2a9a-4d76-add1-d15af8f0263d,c_scale,fl_relative,w_1.0,h_1.0,fl_layer_apply/70ecf291-a18e-4655-9145-146830589c65/W+ZOOMX+VAPORFLY+NEXT%25+4.png");
        descrieri.add("Nike Vaporfly 4");
        paginiWeb.add("https://www.nike.com/ro/t/vaporfly-4-womens-road-racing-shoes-HL90jq");

        linkuriImagini.add("https://www.himalaya.ro/media/catalog/product/P/a/Pantofi_Alergare_Montana_Femei_Salomon_Genesis_GTX_Purple_-_himalaya.ro_-_main.jpg");
        descrieri.add("Salomon Genesis GTX");
        paginiWeb.add("https://www.himalaya.ro/pantofi-alergare-montana-femei-salomon-genesis-gtx-mov-l47588900.html?srsltid=AYCX9vJWQtPUiaypUjGjnKXAUMI5WJDLZOe2RWePVsVqZLZOiRaiWINv");

        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(new Runnable() {
            @Override
            public void run() {
                for (String link : linkuriImagini) {
                    HttpURLConnection con = null;
                    try {
                        URL url = new URL(link);
                        con = (HttpURLConnection) url.openConnection();
                        con.setRequestProperty("User-Agent", "Mozilla/5.0");
                        InputStream is = con.getInputStream();
                        Bitmap bmp = BitmapFactory.decodeStream(is);
                        if (bmp != null) {
                            imagini.add(bmp);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                        if (con != null) {
                            con.disconnect();
                        }
                    }
                }

                // POST-UL SE PUNE ÎN INTERIORUL EXECUTORULUI!
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        for (int i = 0; i < imagini.size(); i++) {
                            lista.add(new ImaginiDomeniu(
                                    descrieri.get(i),
                                    imagini.get(i),
                                    paginiWeb.get(i)
                            ));
                        }

                        ListView lv = findViewById(R.id.imagini);
                        ImagineAdapter adapter = new ImagineAdapter(getApplicationContext(), R.layout.item_imagine, lista);
                        lv.setAdapter(adapter);

                        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                            @Override
                            public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                                Intent intent = new Intent(getApplicationContext(), WebViewActivity.class);
                                intent.putExtra("link", lista.get(position).getLink());
                                startActivity(intent);
                            }
                        });
                    }
                });
            }
        });
    }
}