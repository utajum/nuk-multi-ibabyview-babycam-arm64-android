package com.google.zxing.client.android.result;

import android.app.Activity;
import android.content.DialogInterface;
import android.view.View;
import com.es.nuk.ibabyview.R;
import com.google.zxing.Result;
import com.google.zxing.client.result.ParsedResult;
import com.google.zxing.client.result.ProductParsedResult;

/* loaded from: classes.dex */
public final class ProductResultHandler extends ResultHandler {
    private static final int[] buttons = {R.string.button_product_search, R.string.button_web_search, R.string.button_custom_product_search};

    public ProductResultHandler(Activity activity, ParsedResult result, Result rawResult) {
        super(activity, result, rawResult);
        showGoogleShopperButton(new View.OnClickListener() { // from class: com.google.zxing.client.android.result.ProductResultHandler.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ProductParsedResult productResult = (ProductParsedResult) ProductResultHandler.this.getResult();
                try {
                    ProductResultHandler.this.openGoogleShopper(productResult.getNormalizedProductID());
                } catch (android.content.pm.PackageManager.NameNotFoundException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    @Override // com.google.zxing.client.android.result.ResultHandler
    public int getButtonCount() {
        return hasCustomProductSearch() ? buttons.length : buttons.length - 1;
    }

    @Override // com.google.zxing.client.android.result.ResultHandler
    public int getButtonText(int index) {
        return buttons[index];
    }

    @Override // com.google.zxing.client.android.result.ResultHandler
    public void handleButtonPress(final int index) {
        showNotOurResults(index, new DialogInterface.OnClickListener() { // from class: com.google.zxing.client.android.result.ProductResultHandler.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                ProductParsedResult productResult = (ProductParsedResult) ProductResultHandler.this.getResult();
                switch (index) {
                    case 0:
                        ProductResultHandler.this.openProductSearch(productResult.getNormalizedProductID());
                        break;
                    case 1:
                        ProductResultHandler.this.webSearch(productResult.getNormalizedProductID());
                        break;
                    case 2:
                        ProductResultHandler.this.openURL(ProductResultHandler.this.fillInCustomSearchURL(productResult.getNormalizedProductID()));
                        break;
                }
            }
        });
    }

    @Override // com.google.zxing.client.android.result.ResultHandler
    public int getDisplayTitle() {
        return R.string.result_product;
    }
}
