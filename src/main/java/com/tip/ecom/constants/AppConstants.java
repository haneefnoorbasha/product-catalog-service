package com.tip.ecom.constants;

public final class AppConstants {

    private AppConstants() {}

    public static final String API_BASE_PATH = "/api/v1";
    public static final String PRODUCTS_PATH  = API_BASE_PATH + "/products";

    // Pagination defaults
    public static final int DEFAULT_PAGE_NUMBER = 0;
    public static final int DEFAULT_PAGE_SIZE   = 10;
    public static final int MAX_PAGE_SIZE       = 100;

    // Sort strategy keys
    public static final String SORT_NAME_ASC    = "name_asc";
    public static final String SORT_NAME_DESC   = "name_desc";
    public static final String SORT_PRICE_ASC   = "price_asc";
    public static final String SORT_PRICE_DESC  = "price_desc";
    public static final String SORT_NEWEST      = "newest";
    public static final String SORT_OLDEST      = "oldest";
    public static final String SORT_CATEGORY    = "category";

    // Messages
    public static final String PRODUCT_CREATED  = "Product created successfully";
    public static final String PRODUCT_UPDATED  = "Product updated successfully";
    public static final String PRODUCT_DELETED  = "Product deleted successfully";
    public static final String PRODUCT_FETCHED  = "Product fetched successfully";
    public static final String PRODUCTS_FETCHED = "Products fetched successfully";
}