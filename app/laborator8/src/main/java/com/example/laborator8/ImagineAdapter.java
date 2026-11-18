package com.example.laborator8;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public class ImagineAdapter extends BaseAdapter {

    private Context context;
    private int layoutResource;
    private List<ImaginiDomeniu> lista;

    public ImagineAdapter(Context context, int layoutResource, List<ImaginiDomeniu> lista) {
        this.context = context;
        this.layoutResource = layoutResource;
        this.lista = lista;
    }

    @Override
    public int getCount() {
        return lista.size();
    }

    @Override
    public Object getItem(int position) {
        return lista.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(context);
            convertView = inflater.inflate(layoutResource, parent, false);
        }

        ImageView iv = convertView.findViewById(R.id.imagineIV);
        TextView tv = convertView.findViewById(R.id.textTV);

        ImaginiDomeniu item = lista.get(position);

        if (item.getImagine() != null) {
            iv.setImageBitmap(item.getImagine());
        }
        tv.setText(item.getTextAfisat());

        return convertView;
    }
}
