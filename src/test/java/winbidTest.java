import com.RuoYiApplication;
import com.ruoyi.framework.security.service.SysRegisterService;
import com.ruoyi.project.system.mapper.SysNoticeMapper;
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
public class winbidTest {

    @Autowired
    private SysNoticeMapper sysNoticeMapper;



    @Transactional
    @Test
    public void test() {
        String purchaseNumber = "TCZG20250521162629", agencyName = "江西省尚筑建设工程";
        int i = sysNoticeMapper.setWinBider(purchaseNumber, agencyName);
        if (i > 0) {
            System.out.printf("success");
        }

    }
}

