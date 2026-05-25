package com.umang.productcatalogservice2704.models;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.util.List;

@Entity
public class Category extends BaseModel{
    private String name;
    private String description;

    @OneToMany(mappedBy = "category", fetch = FetchType.EAGER )
    @Fetch(FetchMode.SUBSELECT)
    private List<Product> products;
    @OneToOne(fetch = FetchType.EAGER)
    private CategoryDetails categoryDetails;

    public Category(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public Category() {
    }

    /*
    I want to fetch a category from the db
    id, name, description
     */

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }

    public CategoryDetails getCategoryDetails() {
        return categoryDetails;
    }

    public void setCategoryDetails(CategoryDetails categoryDetails) {
        this.categoryDetails = categoryDetails;
    }
}


/*

P : C = > M : 1
Category : Product => 1:M
1          M
 1       1


ORM will create schema

products
id, name, description, price, image_url, category_id (foreign key)

categories
id, name, description
 */