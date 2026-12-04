package com.example.myandroidapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FridgeAdapter extends RecyclerView.Adapter<FridgeAdapter.FridgeViewHolder> {

    private List<Ingredient> ingredientList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(Ingredient ingredient);
        void onPlusClick(Ingredient ingredient);
        void onMinusClick(Ingredient ingredient);
        void onDeleteClick(Ingredient ingredient);
    }

    public FridgeAdapter(List<Ingredient> ingredientList, OnItemClickListener listener) {
        this.ingredientList = ingredientList;
        this.listener = listener;
    }

    public void setIngredientList(List<Ingredient> ingredientList) {
        this.ingredientList = ingredientList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FridgeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fridge, parent, false);
        return new FridgeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FridgeViewHolder holder, int position) {
        Ingredient ingredient = ingredientList.get(position);
        holder.tvIngredientName.setText(ingredient.getName() != null ? ingredient.getName() : "");
        holder.tvIngredientMeta.setText("Số lượng: " + (ingredient.getQuantity() != null ? ingredient.getQuantity() : ""));
        holder.tvIngredientStatus.setText("Hạn sử dụng: " + (ingredient.getExpiryDate() != null ? ingredient.getExpiryDate() : ""));

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEditClick(ingredient);
        });

        holder.btnPlus.setOnClickListener(v -> {
            if (listener != null) listener.onPlusClick(ingredient);
        });

        holder.btnMinus.setOnClickListener(v -> {
            if (listener != null) listener.onMinusClick(ingredient);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(ingredient);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return ingredientList != null ? ingredientList.size() : 0;
    }

    public static class FridgeViewHolder extends RecyclerView.ViewHolder {
        TextView tvIngredientName, tvIngredientMeta, tvIngredientStatus;
        ImageView btnEdit, btnMinus, btnPlus;

        public FridgeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIngredientName = itemView.findViewById(R.id.tvIngredientName);
            tvIngredientMeta = itemView.findViewById(R.id.tvIngredientMeta);
            tvIngredientStatus = itemView.findViewById(R.id.tvIngredientStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnPlus = itemView.findViewById(R.id.btnPlus);
        }
    }
}
