package com.supcon.trainWeb.Control;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.supcon.trainWeb.Server.TrainProjectService;

@Controller
@RequestMapping("/trainProject")
public class TrainProjectController {

	@Autowired
	private TrainProjectService trainProjectService;
	
	@RequestMapping(name = "导出培训归档资料清单", value = "/exportTrainArchivedMaterials", method = RequestMethod.GET)
	public ResponseEntity<byte[]> exportTrainArchivedMaterials(HttpServletRequest request) throws IOException {
		return trainProjectService.exportTrainArchivedMaterials(request);
	}
	
}
