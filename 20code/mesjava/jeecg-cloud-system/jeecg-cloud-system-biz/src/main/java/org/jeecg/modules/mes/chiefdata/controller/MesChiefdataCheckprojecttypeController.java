package org.jeecg.modules.mes.chiefdata.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.mes.chiefdata.entity.MesChiefdataCheckprojecttype;
import org.jeecg.modules.mes.chiefdata.service.IMesChiefdataCheckprojecttypeService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: 主数据—检测项目类型
 * @Author: jeecg-boot
 * @Date:   2020-09-17
 * @Version: V1.0
 */
@Api(tags="主数据—检测项目类型")
@RestController
@RequestMapping("/chiefdata/mesChiefdataCheckprojecttype")
@Slf4j
public class MesChiefdataCheckprojecttypeController extends JeecgController<MesChiefdataCheckprojecttype, IMesChiefdataCheckprojecttypeService> {
	@Autowired
	private IMesChiefdataCheckprojecttypeService mesChiefdataCheckprojecttypeService;
	
	/**
	 * 分页列表查询
	 *
	 * @param mesChiefdataCheckprojecttype
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "主数据—检测项目类型-分页列表查询")
	@ApiOperation(value="主数据—检测项目类型-分页列表查询", notes="主数据—检测项目类型-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(MesChiefdataCheckprojecttype mesChiefdataCheckprojecttype,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<MesChiefdataCheckprojecttype> queryWrapper = QueryGenerator.initQueryWrapper(mesChiefdataCheckprojecttype, req.getParameterMap());
		Page<MesChiefdataCheckprojecttype> page = new Page<MesChiefdataCheckprojecttype>(pageNo, pageSize);
		IPage<MesChiefdataCheckprojecttype> pageList = mesChiefdataCheckprojecttypeService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param mesChiefdataCheckprojecttype
	 * @return
	 */
	@AutoLog(value = "主数据—检测项目类型-添加")
	@ApiOperation(value="主数据—检测项目类型-添加", notes="主数据—检测项目类型-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody MesChiefdataCheckprojecttype mesChiefdataCheckprojecttype) {
		mesChiefdataCheckprojecttypeService.save(mesChiefdataCheckprojecttype);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param mesChiefdataCheckprojecttype
	 * @return
	 */
	@AutoLog(value = "主数据—检测项目类型-编辑")
	@ApiOperation(value="主数据—检测项目类型-编辑", notes="主数据—检测项目类型-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody MesChiefdataCheckprojecttype mesChiefdataCheckprojecttype) {
		mesChiefdataCheckprojecttypeService.updateById(mesChiefdataCheckprojecttype);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "主数据—检测项目类型-通过id删除")
	@ApiOperation(value="主数据—检测项目类型-通过id删除", notes="主数据—检测项目类型-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		mesChiefdataCheckprojecttypeService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "主数据—检测项目类型-批量删除")
	@ApiOperation(value="主数据—检测项目类型-批量删除", notes="主数据—检测项目类型-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.mesChiefdataCheckprojecttypeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "主数据—检测项目类型-通过id查询")
	@ApiOperation(value="主数据—检测项目类型-通过id查询", notes="主数据—检测项目类型-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		MesChiefdataCheckprojecttype mesChiefdataCheckprojecttype = mesChiefdataCheckprojecttypeService.getById(id);
		if(mesChiefdataCheckprojecttype==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(mesChiefdataCheckprojecttype);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param mesChiefdataCheckprojecttype
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, MesChiefdataCheckprojecttype mesChiefdataCheckprojecttype) {
        return super.exportXls(request, mesChiefdataCheckprojecttype, MesChiefdataCheckprojecttype.class, "主数据—检测项目类型");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, MesChiefdataCheckprojecttype.class);
    }

}
