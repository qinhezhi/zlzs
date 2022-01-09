package org.jeecg.modules.mes.storage.controller;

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
import org.jeecg.modules.mes.storage.entity.MesStorageShelftask;
import org.jeecg.modules.mes.storage.service.IMesStorageShelftaskService;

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
 * @Description: 仓库管理—上架/下架任务
 * @Author: jeecg-boot
 * @Date:   2020-09-14
 * @Version: V1.0
 */
@Api(tags="仓库管理—上架/下架任务")
@RestController
@RequestMapping("/storage/mesStorageShelftask")
@Slf4j
public class MesStorageShelftaskController extends JeecgController<MesStorageShelftask, IMesStorageShelftaskService> {
	@Autowired
	private IMesStorageShelftaskService mesStorageShelftaskService;
	
	/**
	 * 分页列表查询
	 *
	 * @param mesStorageShelftask
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "仓库管理—上架/下架任务-分页列表查询")
	@ApiOperation(value="仓库管理—上架/下架任务-分页列表查询", notes="仓库管理—上架/下架任务-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(MesStorageShelftask mesStorageShelftask,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<MesStorageShelftask> queryWrapper = QueryGenerator.initQueryWrapper(mesStorageShelftask, req.getParameterMap());
		Page<MesStorageShelftask> page = new Page<MesStorageShelftask>(pageNo, pageSize);
		IPage<MesStorageShelftask> pageList = mesStorageShelftaskService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param mesStorageShelftask
	 * @return
	 */
	@AutoLog(value = "仓库管理—上架/下架任务-添加")
	@ApiOperation(value="仓库管理—上架/下架任务-添加", notes="仓库管理—上架/下架任务-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody MesStorageShelftask mesStorageShelftask) {
		mesStorageShelftaskService.save(mesStorageShelftask);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param mesStorageShelftask
	 * @return
	 */
	@AutoLog(value = "仓库管理—上架/下架任务-编辑")
	@ApiOperation(value="仓库管理—上架/下架任务-编辑", notes="仓库管理—上架/下架任务-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody MesStorageShelftask mesStorageShelftask) {
		mesStorageShelftaskService.updateById(mesStorageShelftask);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "仓库管理—上架/下架任务-通过id删除")
	@ApiOperation(value="仓库管理—上架/下架任务-通过id删除", notes="仓库管理—上架/下架任务-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		mesStorageShelftaskService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "仓库管理—上架/下架任务-批量删除")
	@ApiOperation(value="仓库管理—上架/下架任务-批量删除", notes="仓库管理—上架/下架任务-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.mesStorageShelftaskService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "仓库管理—上架/下架任务-通过id查询")
	@ApiOperation(value="仓库管理—上架/下架任务-通过id查询", notes="仓库管理—上架/下架任务-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		MesStorageShelftask mesStorageShelftask = mesStorageShelftaskService.getById(id);
		if(mesStorageShelftask==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(mesStorageShelftask);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param mesStorageShelftask
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, MesStorageShelftask mesStorageShelftask) {
        return super.exportXls(request, mesStorageShelftask, MesStorageShelftask.class, "仓库管理—上架/下架任务");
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
        return super.importExcel(request, response, MesStorageShelftask.class);
    }

}
