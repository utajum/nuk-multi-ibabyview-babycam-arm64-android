package com.google.zxing.multi.qrcode.detector;

import com.google.zxing.NotFoundException;
import com.google.zxing.ReaderException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.DetectorResult;
import com.google.zxing.qrcode.detector.Detector;
import com.google.zxing.qrcode.detector.FinderPatternInfo;
import java.util.Hashtable;
import java.util.Vector;

/* loaded from: classes.dex */
public final class MultiDetector extends Detector {
    private static final DetectorResult[] EMPTY_DETECTOR_RESULTS = new DetectorResult[0];

    public MultiDetector(BitMatrix image) {
        super(image);
    }

    public DetectorResult[] detectMulti(Hashtable hints) throws NotFoundException {
        BitMatrix image = getImage();
        MultiFinderPatternFinder finder = new MultiFinderPatternFinder(image);
        FinderPatternInfo[] info = finder.findMulti(hints);
        if (info == null || info.length == 0) {
            throw NotFoundException.getNotFoundInstance();
        }
        Vector result = new Vector();
        for (FinderPatternInfo finderPatternInfo : info) {
            try {
                result.addElement(processFinderPatternInfo(finderPatternInfo));
            } catch (ReaderException e) {
            }
        }
        if (result.isEmpty()) {
            return EMPTY_DETECTOR_RESULTS;
        }
        DetectorResult[] resultArray = new DetectorResult[result.size()];
        for (int i = 0; i < result.size(); i++) {
            resultArray[i] = (DetectorResult) result.elementAt(i);
        }
        return resultArray;
    }
}
