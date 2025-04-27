import com.RuoYiApplication;
import com.ruoyi.framework.security.service.SysRegisterService;
import com.ruoyi.project.system.service.ISysDeptService;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.vo.AgencyBaseVO;
import com.workplat.imall.vo.login.LoginInfoVO;
import com.workplat.utils.BeanUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.transaction.Transactional;
import java.util.List;

@SpringBootTest(classes = RuoYiApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class test {

    @Autowired
    private AgencyService agencyService;
    @Autowired
    private LoginInfoService loginInfoService;
    @Autowired
    private ISysDeptService deptService;
    @Autowired
    private SysRegisterService sysRegisterService;


    @Transactional
    @Test
    public void test() {
        List<AgencyBase> list = agencyService.findAllList();
        for (AgencyBase agencyBase : list) {
            AgencyBaseVO agencyBaseVO = new AgencyBaseVO();
            BeanUtils.copyProperties(agencyBase, agencyBaseVO);
            //新增到dept表
            Long deptId = deptService.insertDeptFromAgency(agencyBaseVO);
            LoginInfo loginInfo = loginInfoService.findByRelationId(agencyBase.getId());
            if(loginInfo != null){
                LoginInfoVO loginInfoVO = new LoginInfoVO();
                BeanUtils.copyProperties(loginInfo, loginInfoVO);
                loginInfoVO.setPassword("111111");//初始密码
                //保存到user表
                sysRegisterService.registerAgencyUser(loginInfoVO, deptId, agencyBase.getLinkManEmail());
            } else {
                System.out.println(agencyBase);
            }
        }



    }
}

