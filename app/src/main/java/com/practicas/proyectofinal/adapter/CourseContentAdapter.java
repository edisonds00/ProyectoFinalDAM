package com.practicas.proyectofinal.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.practicas.proyectofinal.R;
import com.practicas.proyectofinal.model.CourseModule;

import java.util.List;

public class CourseContentAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_SECTION = 0;
    private static final int TYPE_MODULE = 1;

    private List<Object> items;
    private Context context;
    private OnModuleClickListener listener;

    public interface OnModuleClickListener {
        void onModuleClick(CourseModule module);
    }

    public void setOnModuleClickListener(OnModuleClickListener listener) {
        this.listener = listener;
    }

    public CourseContentAdapter(Context context, List<Object> items) {
        this.context = context;
        this.items = items;
    }

    @Override
    public int getItemViewType(int position) {
        if (items.get(position) instanceof String) {
            return TYPE_SECTION;
        }
        return TYPE_MODULE;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_SECTION) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.course_section_header, parent, false);
            return new SectionViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.course_content_list_item, parent, false);
            return new ModuleViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (getItemViewType(position) == TYPE_SECTION) {
            SectionViewHolder sectionHolder = (SectionViewHolder) holder;
            sectionHolder.sectionName.setText((String) items.get(position));
        } else {
            ModuleViewHolder moduleHolder = (ModuleViewHolder) holder;
            CourseModule module = (CourseModule) items.get(position);
            moduleHolder.moduleName.setText(module.getName());

            Glide.with(context)
                 .load(module.getModIconUrl())
                 .into(moduleHolder.moduleIcon);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class SectionViewHolder extends RecyclerView.ViewHolder {
        TextView sectionName;

        public SectionViewHolder(View view) {
            super(view);
            sectionName = view.findViewById(R.id.section_name);
        }
    }

    public class ModuleViewHolder extends RecyclerView.ViewHolder {
        ImageView moduleIcon;
        TextView moduleName;

        public ModuleViewHolder(View view) {
            super(view);
            moduleIcon = view.findViewById(R.id.module_icon);
            moduleName = view.findViewById(R.id.module_name);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    if(items.get(position) instanceof CourseModule) {
                        listener.onModuleClick((CourseModule) items.get(position));
                    }
                }
            });
        }
    }
}
