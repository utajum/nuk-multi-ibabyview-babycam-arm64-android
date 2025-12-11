package com.google.zxing.client.android.result;

import android.app.Activity;
import android.telephony.PhoneNumberUtils;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.StyleSpan;
import com.es.nuk.ibabyview.R;
import com.google.zxing.client.result.AddressBookParsedResult;
import com.google.zxing.client.result.ParsedResult;
import java.text.DateFormat;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;

/* loaded from: classes.dex */
public final class AddressBookResultHandler extends ResultHandler {
    private static final DateFormat[] DATE_FORMATS = {new SimpleDateFormat("yyyyMMdd"), new SimpleDateFormat("yyyyMMdd'T'HHmmss"), new SimpleDateFormat("yyyy-MM-dd"), new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")};
    private int buttonCount;
    private final boolean[] fields;

    private int mapIndexToAction(int index) {
        if (index < this.buttonCount) {
            int count = -1;
            for (int x = 0; x < 4; x++) {
                if (this.fields[x]) {
                    count++;
                }
                if (count == index) {
                    return x;
                }
            }
        }
        return -1;
    }

    public AddressBookResultHandler(Activity activity, ParsedResult result) {
        super(activity, result);
        AddressBookParsedResult addressResult = (AddressBookParsedResult) result;
        String[] addresses = addressResult.getAddresses();
        boolean hasAddress = addresses != null && addresses.length > 0 && addresses[0].length() > 0;
        String[] phoneNumbers = addressResult.getPhoneNumbers();
        boolean hasPhoneNumber = phoneNumbers != null && phoneNumbers.length > 0;
        String[] emails = addressResult.getEmails();
        boolean hasEmailAddress = emails != null && emails.length > 0;
        this.fields = new boolean[4];
        this.fields[0] = true;
        this.fields[1] = hasAddress;
        this.fields[2] = hasPhoneNumber;
        this.fields[3] = hasEmailAddress;
        this.buttonCount = 0;
        for (int x = 0; x < 4; x++) {
            if (this.fields[x]) {
                this.buttonCount++;
            }
        }
    }

    @Override // com.google.zxing.client.android.result.ResultHandler
    public int getButtonCount() {
        return this.buttonCount;
    }

    @Override // com.google.zxing.client.android.result.ResultHandler
    public int getButtonText(int index) {
        int action = mapIndexToAction(index);
        switch (action) {
            case 0:
                return R.string.button_add_contact;
            case 1:
                return R.string.button_show_map;
            case 2:
                return R.string.button_dial;
            case 3:
                return R.string.button_email;
            default:
                throw new ArrayIndexOutOfBoundsException();
        }
    }

    @Override // com.google.zxing.client.android.result.ResultHandler
    public void handleButtonPress(int index) {
        AddressBookParsedResult addressResult = (AddressBookParsedResult) getResult();
        String[] addresses = addressResult.getAddresses();
        String address1 = (addresses == null || addresses.length < 1) ? null : addresses[0];
        int action = mapIndexToAction(index);
        switch (action) {
            case 0:
                addContact(addressResult.getNames(), addressResult.getPhoneNumbers(), addressResult.getEmails(), addressResult.getNote(), address1, addressResult.getOrg(), addressResult.getTitle());
                break;
            case 1:
                String[] names = addressResult.getNames();
                String title = names != null ? names[0] : null;
                searchMap(address1, title);
                break;
            case 2:
                dialPhone(addressResult.getPhoneNumbers()[0]);
                break;
            case 3:
                sendEmail(addressResult.getEmails()[0], null, null);
                break;
        }
    }

    private static Date parseDate(String s) {
        for (DateFormat currentFomat : DATE_FORMATS) {
            synchronized (currentFomat) {
                currentFomat.setLenient(false);
                Date result = currentFomat.parse(s, new ParsePosition(0));
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    @Override // com.google.zxing.client.android.result.ResultHandler
    public CharSequence getDisplayContents() {
        Date date;
        AddressBookParsedResult result = (AddressBookParsedResult) getResult();
        StringBuffer contents = new StringBuffer(100);
        ParsedResult.maybeAppend(result.getNames(), contents);
        int namesLength = contents.length();
        String pronunciation = result.getPronunciation();
        if (pronunciation != null && pronunciation.length() > 0) {
            contents.append("\n(");
            contents.append(pronunciation);
            contents.append(')');
        }
        ParsedResult.maybeAppend(result.getTitle(), contents);
        ParsedResult.maybeAppend(result.getOrg(), contents);
        ParsedResult.maybeAppend(result.getAddresses(), contents);
        String[] numbers = result.getPhoneNumbers();
        if (numbers != null) {
            for (String number : numbers) {
                ParsedResult.maybeAppend(PhoneNumberUtils.formatNumber(number), contents);
            }
        }
        ParsedResult.maybeAppend(result.getEmails(), contents);
        ParsedResult.maybeAppend(result.getURL(), contents);
        String birthday = result.getBirthday();
        if (birthday != null && birthday.length() > 0 && (date = parseDate(birthday)) != null) {
            ParsedResult.maybeAppend(DateFormat.getDateInstance().format(Long.valueOf(date.getTime())), contents);
        }
        ParsedResult.maybeAppend(result.getNote(), contents);
        if (namesLength > 0) {
            Spannable styled = new SpannableString(contents.toString());
            styled.setSpan(new StyleSpan(1), 0, namesLength, 0);
            return styled;
        }
        return contents.toString();
    }

    @Override // com.google.zxing.client.android.result.ResultHandler
    public int getDisplayTitle() {
        return R.string.result_address_book;
    }
}
