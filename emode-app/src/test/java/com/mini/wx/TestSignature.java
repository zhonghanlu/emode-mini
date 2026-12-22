package com.mini.wx;

import cn.hutool.json.JSONUtil;
import com.mini.common.utils.wx.WxPayService;
import com.mini.common.utils.wx.encrypt.WxSignature;
import com.mini.common.utils.wx.model.WeResourcedDTO;
import com.mini.common.utils.wx.model.WxPayBackRequest;
import com.mini.web.ModeApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

/**
 * @author zhl
 * @create 2025/4/3 14:28
 */
@SpringBootTest(classes = ModeApplication.class)
class TestSignature {

    @Resource
    private WxSignature wxSignature;

    @Resource
    private WxPayService wxPayService;

    @Test
    void test() {

        // https://api.mch.weixin.qq.com/v3/pay/transactions/out-trade-no/123123123?mchid=1706596063

//        System.out.println(wxSignature.signature(WxSignatureType.PATH, MethodType.GET, "/v3/pay/transactions/jsapi", null));

        // 微信支付回调serial:PUB_KEY_ID_0117065960632025040100389200002870
        // 回执签名:qfVq9LclWOg/MhN4Mzv+kjy95+jbg1Gd2PyR1fy1ltngKA5G928aUhRTJYIFN8ltI+NtjXmpB5nVN4SKJDzBX8RsWmuYIFdsT913Cvwjhr5JVGsZtcRUD3bK97DEUw3l8Ls4LfTf5g1EVxjJeG41Gt04mup0qpuW9fWNwZfBKyHhzd1ILdt65peSBgb/18JBti5hlKF1RNGmKR0uGNw96bGepSQV14xKCbRzktNHperClsYQZ610bnMiRffRVdLd079AG0qcL98/J6RoDeMJwBngYUjKSJgmyPWEXs2kwIG6tLiFGesTHIQHgzCIQIXUQH5qYqetHUaAtE2tnl+jAg==
        // 回执时间:1749105360
        // 回执nonce:dA3Xfri62FhfN0pi0tL3kmUqifgV93Pz


        // 回执报文:WxPayBackRequest(id=2c183fc7-ccfa-54d9-b6ab-bc0fd280818a,
        // create_time=2025-06-05T14:36:00+08:00,
        // resource_type=encrypt-resource,
        // event_type=TRANSACTION.SUCCESS,
        // resource=WeResourcedDTO(original_type=transaction,
        // algorithm=AEAD_AES_256_GCM,
        // ciphertext=U5M1vSehZkVBF3T6ffXwf60r2nhFhDQqTTkENejP0Us5qnQbqox5xDepRAwAaUQhoXWxQIqeDcwXmnxWbiqNUzvCISEbxzeQcvEzizEACCXs4pT79l6PFDKFVA+bcRCzrH5FO+MVmHuHiixdryUldFY4hZ6GbpWYxmXG79cUlgFox5BZqLZyJSS0fDQ3aHcYkea2dge16s9p+icrW5o8O9yADquG6A6/YpCDxTKdruJxkY1uA6EtgcOAd2TPzI7w5m1uhm/E8XDSOADx1zLmzklim4pRkSklTnKPKK78vQL//XfmfgdzIFFTWHw+EsSItAeGOS4Ew6RHvS95IgZGXpo+rwQ4aeb7ICgpjL7DHtwbx+NdGRJyB0U05NojPVVZYz5wZKChNY5L3/U+8HpGWbTSgMoeMy5SLhswrviLnezmBBfS9Q4NibVsxAeuOKLEjubOfmw64UyEENIyLECBURK8k/2PGVrYIuaBcT/o51lyaEy8+3FY/HonaU/4S1x6gjnLomwDEJFaD6BtGb/Axq231cquNltuY9K2eU8fnqfQ1+r+y0rH1Wpufoo4N/Zdgg==,
        // associated_data=transaction,
        // nonce=0S994roRv2sD),
        // summary=支付成功)


        // 微信支付回调serial:PUB_KEY_ID_0117065960632025040100389200002870,
        // 回执签名:qfVq9LclWOg/MhN4Mzv+kjy95+jbg1Gd2PyR1fy1ltngKA5G928aUhRTJYIFN8ltI+NtjXmpB5nVN4SKJDzBX8RsWmuYIFdsT913Cvwjhr5JVGsZtcRUD3bK97DEUw3l8Ls4LfTf5g1EVxjJeG41Gt04mup0qpuW9fWNwZfBKyHhzd1ILdt65peSBgb/18JBti5hlKF1RNGmKR0uGNw96bGepSQV14xKCbRzktNHperClsYQZ610bnMiRffRVdLd079AG0qcL98/J6RoDeMJwBngYUjKSJgmyPWEXs2kwIG6tLiFGesTHIQHgzCIQIXUQH5qYqetHUaAtE2tnl+jAg==,
        // 回执时间:1749105360,
        // 回执nonce:dA3Xfri62FhfN0pi0tL3kmUqifgV93Pz,
        // 回执报文:WxPayBackRequest(id=2c183fc7-ccfa-54d9-b6ab-bc0fd280818a, create_time=2025-06-05T14:36:00+08:00, resource_type=encrypt-resource, event_type=TRANSACTION.SUCCESS, resource=WeResourcedDTO(original_type=transaction, algorithm=AEAD_AES_256_GCM, ciphertext=U5M1vSehZkVBF3T6ffXwf60r2nhFhDQqTTkENejP0Us5qnQbqox5xDepRAwAaUQhoXWxQIqeDcwXmnxWbiqNUzvCISEbxzeQcvEzizEACCXs4pT79l6PFDKFVA+bcRCzrH5FO+MVmHuHiixdryUldFY4hZ6GbpWYxmXG79cUlgFox5BZqLZyJSS0fDQ3aHcYkea2dge16s9p+icrW5o8O9yADquG6A6/YpCDxTKdruJxkY1uA6EtgcOAd2TPzI7w5m1uhm/E8XDSOADx1zLmzklim4pRkSklTnKPKK78vQL//XfmfgdzIFFTWHw+EsSItAeGOS4Ew6RHvS95IgZGXpo+rwQ4aeb7ICgpjL7DHtwbx+NdGRJyB0U05NojPVVZYz5wZKChNY5L3/U+8HpGWbTSgMoeMy5SLhswrviLnezmBBfS9Q4NibVsxAeuOKLEjubOfmw64UyEENIyLECBURK8k/2PGVrYIuaBcT/o51lyaEy8+3FY/HonaU/4S1x6gjnLomwDEJFaD6BtGb/Axq231cquNltuY9K2eU8fnqfQ1+r+y0rH1Wpufoo4N/Zdgg==, associated_data=transaction, nonce=0S994roRv2sD), summary=支付成功)

        WeResourcedDTO weResourcedDTO = new WeResourcedDTO();
        weResourcedDTO.setOriginal_type("transaction");
        weResourcedDTO.setAlgorithm("AEAD_AES_256_GCM");
        weResourcedDTO.setCiphertext("U5M1vSehZkVBF3T6ffXwf60r2nhFhDQqTTkENejP0Us5qnQbqox5xDepRAwAaUQhoXWxQIqeDcwXmnxWbiqNUzvCISEbxzeQcvEzizEACCXs4pT79l6PFDKFVA+bcRCzrH5FO+MVmHuHiixdryUldFY4hZ6GbpWYxmXG79cUlgFox5BZqLZyJSS0fDQ3aHcYkea2dge16s9p+icrW5o8O9yADquG6A6/YpCDxTKdruJxkY1uA6EtgcOAd2TPzI7w5m1uhm/E8XDSOADx1zLmzklim4pRkSklTnKPKK78vQL//XfmfgdzIFFTWHw+EsSItAeGOS4Ew6RHvS95IgZGXpo+rwQ4aeb7ICgpjL7DHtwbx+NdGRJyB0U05NojPVVZYz5wZKChNY5L3/U+8HpGWbTSgMoeMy5SLhswrviLnezmBBfS9Q4NibVsxAeuOKLEjubOfmw64UyEENIyLECBURK8k/2PGVrYIuaBcT/o51lyaEy8+3FY/HonaU/4S1x6gjnLomwDEJFaD6BtGb/Axq231cquNltuY9K2eU8fnqfQ1+r+y0rH1Wpufoo4N/Zdgg==");
        weResourcedDTO.setAssociated_data("transaction");
        weResourcedDTO.setNonce("0S994roRv2sD");

        WxPayBackRequest wxPayBackRequest = new WxPayBackRequest();
        wxPayBackRequest.setId("2c183fc7-ccfa-54d9-b6ab-bc0fd280818a");
        wxPayBackRequest.setCreate_time("2025-06-05T14:36:00+08:00");
        wxPayBackRequest.setResource_type("encrypt-resource");
        wxPayBackRequest.setEvent_type("TRANSACTION.SUCCESS");
        wxPayBackRequest.setResource(weResourcedDTO);
        wxPayBackRequest.setSummary("支付成功");


        String requestBody = JSONUtil.toJsonStr(wxPayBackRequest);

        System.out.println(requestBody);


//        WxPayBackDTO wxPayBackDTO = wxPayService.decryptBackInfo(wxPayBackRequest.getResource());
//        System.out.println(wxPayBackDTO);

        boolean verify = wxPayService.verify("1749105360",
                "dA3Xfri62FhfN0pi0tL3kmUqifgV93Pz",
                requestBody,
                "qfVq9LclWOg/MhN4Mzv+kjy95+jbg1Gd2PyR1fy1ltngKA5G928aUhRTJYIFN8ltI+NtjXmpB5nVN4SKJDzBX8RsWmuYIFdsT913Cvwjhr5JVGsZtcRUD3bK97DEUw3l8Ls4LfTf5g1EVxjJeG41Gt04mup0qpuW9fWNwZfBKyHhzd1ILdt65peSBgb/18JBti5hlKF1RNGmKR0uGNw96bGepSQV14xKCbRzktNHperClsYQZ610bnMiRffRVdLd079AG0qcL98/J6RoDeMJwBngYUjKSJgmyPWEXs2kwIG6tLiFGesTHIQHgzCIQIXUQH5qYqetHUaAtE2tnl+jAg==");
        System.out.println(verify);
//        WxPayBackDTO wxPayBackDTO = wxPayService.queryPayStatus(1682764692717600L);
//        System.out.println(wxPayBackDTO);
    }

}
