package com.example.myandroidapp;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private List<Recipe> recipeList;
    private OnItemClickListener listener;
    private OnFavoriteClickListener favoriteClickListener;

    public interface OnItemClickListener {
        void onRecipeClick(Recipe recipe);
    }

    public interface OnFavoriteClickListener {
        void onFavoriteClick(Recipe recipe, int position);
    }

    public RecipeAdapter(List<Recipe> recipeList, OnItemClickListener listener) {
        this.recipeList = recipeList;
        this.listener = listener;
    }

    public RecipeAdapter(List<Recipe> recipeList, OnItemClickListener listener, OnFavoriteClickListener favoriteClickListener) {
        this.recipeList = recipeList;
        this.listener = listener;
        this.favoriteClickListener = favoriteClickListener;
    }

    public void setOnFavoriteClickListener(OnFavoriteClickListener favoriteClickListener) {
        this.favoriteClickListener = favoriteClickListener;
    }

    public void setRecipeList(List<Recipe> recipeList) {
        this.recipeList = recipeList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipeList.get(position);
        holder.tvRecipeTitle.setText(recipe.getTitle() != null ? recipe.getTitle() : "");
        holder.tvRecipeMeta.setText(recipe.getMeta() != null ? recipe.getMeta() : "");
        
        int match = recipe.getMatchPercentage();
        holder.tvMatchPercentage.setText("Khớp " + match + "% với tủ lạnh");
        holder.progressBarMatch.setProgress(match);

        List<String> missing = recipe.getMissingIngredients();
        if (missing != null && !missing.isEmpty()) {
            holder.tvMissingIngredients.setText("Thiếu nguyên liệu: " + TextUtils.join(", ", missing));
            holder.tvMissingIngredients.setVisibility(View.VISIBLE);
        } else {
            holder.tvMissingIngredients.setVisibility(View.GONE);
        }

        if (recipe.isShouldCookSoon()) {
            holder.tvShouldCookSoon.setVisibility(View.VISIBLE);
        } else {
            holder.tvShouldCookSoon.setVisibility(View.GONE);
        }

        String allergy = recipe.getAllergyWarning();
        if (allergy != null && !allergy.trim().isEmpty()) {
            holder.tvAllergyWarning.setText("⚠️ Cảnh báo dị ứng: " + allergy);
            holder.tvAllergyWarning.setVisibility(View.VISIBLE);
        } else {
            holder.tvAllergyWarning.setVisibility(View.GONE);
        }

        if (holder.btnFavorite != null) {
            if (recipe.isFavorite()) {
                holder.btnFavorite.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), R.color.primary_green));
            } else {
                holder.btnFavorite.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_secondary));
            }

            holder.btnFavorite.setOnClickListener(v -> {
                int adapterPos = holder.getAdapterPosition();
                if (adapterPos != RecyclerView.NO_POSITION && favoriteClickListener != null) {
                    favoriteClickListener.onFavoriteClick(recipe, adapterPos);
                }
            });
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onRecipeClick(recipe);
        });
    }

    @Override
    public int getItemCount() {
        return recipeList != null ? recipeList.size() : 0;
    }

    public static class RecipeViewHolder extends RecyclerView.ViewHolder {
        TextView tvRecipeTitle, tvRecipeMeta, tvMatchPercentage, tvMissingIngredients, tvShouldCookSoon, tvAllergyWarning;
        ProgressBar progressBarMatch;
        ImageView btnFavorite;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRecipeTitle = itemView.findViewById(R.id.tvRecipeTitle);
            tvRecipeMeta = itemView.findViewById(R.id.tvRecipeMeta);
            tvMatchPercentage = itemView.findViewById(R.id.tvMatchPercentage);
            tvMissingIngredients = itemView.findViewById(R.id.tvMissingIngredients);
            tvShouldCookSoon = itemView.findViewById(R.id.tvShouldCookSoon);
            tvAllergyWarning = itemView.findViewById(R.id.tvAllergyWarning);
            progressBarMatch = itemView.findViewById(R.id.progressBarMatch);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
        }
    }
}
