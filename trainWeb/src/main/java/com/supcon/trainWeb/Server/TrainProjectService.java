package com.supcon.trainWeb.Server;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.DistributionBase;

/**
 * 培训项目Service
 * @author lijiaxin
 * @date 2023年7月14日
 *
 */
@Service
public class TrainProjectService {

	private final Logger logger = LoggerFactory.getLogger(TrainProjectService.class);
	
	@Autowired
	private DistributionBase distributionBase;
	
	/**
	 * 导出培训归档资料清单
	 * @param request
	 * @return
	 * @throws IOException
	 */
	public ResponseEntity<byte[]> exportTrainArchivedMaterials(HttpServletRequest request) throws IOException {
		ResponseEntity<byte[]> response = null;
		
		Map<String, Object> map = new HashMap<>();
		map.put("projectName", "三级安全培训");
		map.put("creator", "lijiaxin");
		map.put("startTime", "2022-11-17");
		map.put("member", "新员工");
		map.put("nums", "10");
		List<Map<String, Object>> materialTable = new ArrayList<>();
		int totalNums = 0;
		int totalPages = 0;
		for (int i = 0; i < 15; i++) {
			Map<String, Object> material = new HashMap<>();
			material.put("number", String.valueOf(i + 1));    // Integer.toString(i)
			material.put("name", "《培训项目实施计划》");
			material.put("code", "MS-3-EDCC-004/01");
			material.put("nums", "1");
			material.put("pages", "100");
			material.put("remark", "");
			materialTable.add(material);
		}
		map.put("materialTable", materialTable);
		map.put("totalNums", String.valueOf(totalNums));
		map.put("totalPages", String.valueOf(totalPages));
		map.put("safeguard", "高新区（滨江）人才中心");
		map.put("archiveDate", "2023-07-14");
		
		ServletContext servletContext = request.getServletContext();
		String templateFile = servletContext.getRealPath("/trainWeb/template/word");    // 模板文件所在位置
		String xmlName = "train_archived_materials.xml";
		String docxName = "train_archived_materials.docx";
		String customName = "train_archived_materials_export.doc";
		response = CommonHelper.exportFile(map, templateFile, xmlName, docxName, customName, false, null, distributionBase, true);
		
		return response;
	}
	
}
