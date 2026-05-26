package com.projectmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectmanager.entity.procurement.Bidding;
import com.projectmanager.mapper.BiddingMapper;
import com.projectmanager.service.BiddingService;
import org.springframework.stereotype.Service;

@Service
public class BiddingServiceImpl extends ServiceImpl<BiddingMapper, Bidding> implements BiddingService {
}
