package com.google.zxing.client.android.result;

import android.app.Activity;
import android.content.DialogInterface;
import android.view.View;
import com.es.nuk.ibabyview.R;
import com.google.zxing.Result;
import com.google.zxing.client.result.ISBNParsedResult;
import com.google.zxing.client.result.ParsedResult;

/* loaded from: classes.dex */
public final class ISBNResultHandler extends ResultHandler {
    private static final int[] buttons = {R.string.button_product_search, R.string.button_book_search, R.string.button_search_book_contents, R.string.button_custom_product_search};

    public ISBNResultHandler(Activity activity, ParsedResult result, Result rawResult) {
        super(activity, result, rawResult);
        showGoogleShopperButton(new View.OnClickListener() { // from class: com.google.zxing.client.android.result.ISBNResultHandler.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ISBNParsedResult isbnResult = (ISBNParsedResult) ISBNResultHandler.this.getResult();
                try {
                    ISBNResultHandler.this.openGoogleShopper(isbnResult.getISBN());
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
        showNotOurResults(index, new DialogInterface.OnClickListener() { // from class: com.google.zxing.client.android.result.ISBNResultHandler.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                ISBNParsedResult isbnResult = (ISBNParsedResult) ISBNResultHandler.this.getResult();
                switch (index) {
                    case 0:
                        ISBNResultHandler.this.openProductSearch(isbnResult.getISBN());
                        break;
                    case 1:
                        ISBNResultHandler.this.openBookSearch(isbnResult.getISBN());
                        break;
                    case 2:
                        ISBNResultHandler.this.searchBookContents(isbnResult.getISBN());
                        break;
                    case 3:
                        ISBNResultHandler.this.openURL(ISBNResultHandler.this.fillInCustomSearchURL(isbnResult.getISBN()));
                        break;
                }
            }
        });
    }

    @Override // com.google.zxing.client.android.result.ResultHandler
    public int getDisplayTitle() {
        return R.string.result_isbn;
    }
}
