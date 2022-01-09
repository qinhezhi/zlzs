package com.example.pdfandword;

import com.example.pdfandword.controller.conmap;
import com.example.pdfandword.util.OssBootUtil;
import com.example.pdfandword.util.WordUtil;
import com.example.pdfandword.util.fhlv;
import fr.opensagres.xdocreport.utils.StringUtils;
import net.sf.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

@RunWith(SpringRunner.class)
@SpringBootTest
public class PdfandwordApplicationTests {

	@Test
	public void contextLoads() {

//		杨金花，350783198409110965，13774643339
//		String name = "杨金花";
//		String idNumber = "350783198409110965";
//		String phonenumber = "13774643339";
//		String res
//				= fhlv.fhlvquery(name, idNumber, phonenumber);
//		System.out.println(res);
//		if (StringUtils.isNotEmpty(res)) {
//		JSONObject json = JSONObject.fromObject(res);
//		if ("200".equals(json.get("code").toString())) {
//			String body = json.get("body").toString();
//			JSONObject jsonbody = JSONObject.fromObject(body);
//			String id = "";
//			id = jsonbody.get("id").toString();
//			if (StringUtils.isNotEmpty(id)) {
//				String pdf = fhlv.fhlvpdf(id);
//				System.out.println(pdf);
//			}
//		}
//	}
 //
//		String res = fhlv.fhlvpdf("F00042020052009442651135516138354167");
//		System.out.println(res);
//		String pdf = fhlv.fhlvpdf(orderNo);
//		JSONObject jsonpdf = JSONObject.fromObject(pdf);
//		if ("200".equals(jsonpdf.get("code").toString())) {
//			String pdfbody = jsonpdf.get("body").toString();
//			JSONObject jsonbodypdf = JSONObject.fromObject(pdfbody);
//			String base64pdf = jsonbodypdf.get("fileStr").toString();
//			String pdfpath = uploadpath;
//			String fileurlpdf = uploadpath +orderNo+".pdf" ;
//			this.base64StringToPdf(base64pdf,fileurlpdf);
//			File file = new File(fileurlpdf);
//			res = OssBootUtil.uploadlocalfile(file,"fuquery","abkj");
//		}

//		String	conUrl = "https://abkj.oss-cn-beijing.aliyuncs.com/hetong/%E5%90%88%E5%90%8C%E6%A8%A1%E6%9D%BF.docx";
//		String path = "abkj";
//		String tmpFile = path +  conUrl.substring(conUrl.length()-10,conUrl.length());
//		try{
//			WordUtil.download(conUrl,tmpFile);//首先下载模板
//		}catch (Exception e){
//		}
//		Map<String, String> data = new HashMap<String, String>();
//
//					data.put("xm", "姓名");
//
//		try {
//			String url = WordUtil.build(new File(tmpFile), data, path, "test", "htcode");
// 		} catch (Exception e) {
// 		}






	}

}
