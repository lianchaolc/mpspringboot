package com.example.demo_mpv.server.impl;



import com.example.demo_mpv.bean.CashBox;
import com.example.demo_mpv.server.CashBoxService;
import org.springframework.stereotype.Service;

//@Service
//public class CashBoxServiceImpl implements CashBoxService {
//    @Override
//    public boolean save(CashBox cashbox) {
//        return false;
//    }
//}





import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo_mpv.bean.CashBox;
import com.example.demo_mpv.mapper.CashBoxMapper;
import com.example.demo_mpv.server.CashBoxService;
import org.springframework.stereotype.Service;

@Service
public class CashBoxServiceImpl extends ServiceImpl<CashBoxMapper, CashBox> implements CashBoxService {
}
