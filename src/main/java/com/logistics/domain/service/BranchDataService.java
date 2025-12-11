package com.logistics.domain.service;

import com.logistics.domain.model.Address;
import com.logistics.domain.model.Branch;
import com.logistics.domain.model.BranchType;

import java.util.*;

/**
 * 网点数据服务
 * 管理中国各省份的网点数据
 */
public class BranchDataService {
    
    // 中国省份列表
    private static final Map<String, List<BranchInfo>> PROVINCE_BRANCHES = new HashMap<>();
    
    static {
        initializeProvinceBranches();
    }
    
    /**
     * 初始化各省份网点数据
     */
    private static void initializeProvinceBranches() {
        // 北京市
        addBranches("Beijing", Arrays.asList(
            new BranchInfo("Beijing", "Chaoyang", "Beijing Chaoyang Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Beijing", "Haidian", "Beijing Haidian Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Beijing", "Fengtai", "Beijing Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 上海市
        addBranches("Shanghai", Arrays.asList(
            new BranchInfo("Shanghai", "Pudong", "Shanghai Sorting Center", BranchType.ORIGIN_BRANCH),
            new BranchInfo("Shanghai", "Huangpu", "Shanghai Huangpu Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Shanghai", "Xuhui", "Shanghai Xuhui Branch", BranchType.DESTINATION_BRANCH)
        ));
        
        // 广东省
        addBranches("Guangdong", Arrays.asList(
            new BranchInfo("Guangzhou", "Tianhe", "Guangzhou Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Shenzhen", "Futian", "Shenzhen Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Dongguan", "Nancheng", "Dongguan Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 浙江省
        addBranches("Zhejiang", Arrays.asList(
            new BranchInfo("Hangzhou", "Xihu", "Hangzhou Transfer Station", BranchType.TRANSFER_STATION),
            new BranchInfo("Ningbo", "Haishu", "Ningbo Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Wenzhou", "Lucheng", "Wenzhou Destination Branch", BranchType.DESTINATION_BRANCH)
        ));
        
        // 江苏省
        addBranches("Jiangsu", Arrays.asList(
            new BranchInfo("Nanjing", "Gulou", "Nanjing Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Suzhou", "Gusu", "Suzhou Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Wuxi", "Liangxi", "Wuxi Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 四川省
        addBranches("Sichuan", Arrays.asList(
            new BranchInfo("Chengdu", "Jinjiang", "Chengdu Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Mianyang", "Fucheng", "Mianyang Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Leshan", "Shizhong", "Leshan Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 湖北省
        addBranches("Hubei", Arrays.asList(
            new BranchInfo("Wuhan", "Jianghan", "Wuhan Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Xiangyang", "Xiangcheng", "Xiangyang Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Yichang", "Xiling", "Yichang Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 河南省
        addBranches("Henan", Arrays.asList(
            new BranchInfo("Zhengzhou", "Jinshui", "Zhengzhou Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Luoyang", "Xigong", "Luoyang Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Xinxiang", "Weibin", "Xinxiang Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 山东省
        addBranches("Shandong", Arrays.asList(
            new BranchInfo("Jinan", "Lixia", "Jinan Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Qingdao", "Shinan", "Qingdao Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Yantai", "Zhifu", "Yantai Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 湖南省
        addBranches("Hunan", Arrays.asList(
            new BranchInfo("Changsha", "Yuelu", "Changsha Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Zhuzhou", "Hetang", "Zhuzhou Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Xiangtan", "Yuhu", "Xiangtan Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 福建省
        addBranches("Fujian", Arrays.asList(
            new BranchInfo("Fuzhou", "Gulou", "Fuzhou Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Xiamen", "Siming", "Xiamen Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Quanzhou", "Fengze", "Quanzhou Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 安徽省
        addBranches("Anhui", Arrays.asList(
            new BranchInfo("Hefei", "Luyang", "Hefei Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Wuhu", "Jinghu", "Wuhu Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Bengbu", "Longzihu", "Bengbu Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 河北省
        addBranches("Hebei", Arrays.asList(
            new BranchInfo("Shijiazhuang", "Qiaoxi", "Shijiazhuang Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Tangshan", "Lunan", "Tangshan Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Baoding", "Lianchi", "Baoding Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 辽宁省
        addBranches("Liaoning", Arrays.asList(
            new BranchInfo("Shenyang", "Heping", "Shenyang Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Dalian", "Zhongshan", "Dalian Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Anshan", "Tiedong", "Anshan Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 陕西省
        addBranches("Shaanxi", Arrays.asList(
            new BranchInfo("Xian", "Yanta", "Xian Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Xianyang", "Qindu", "Xianyang Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Baoji", "Weibin", "Baoji Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 江西省
        addBranches("Jiangxi", Arrays.asList(
            new BranchInfo("Nanchang", "Donghu", "Nanchang Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Jiujiang", "Xunyang", "Jiujiang Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Ganzhou", "Zhanggong", "Ganzhou Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 重庆市
        addBranches("Chongqing", Arrays.asList(
            new BranchInfo("Chongqing", "Yuzhong", "Chongqing Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Chongqing", "Jiangbei", "Chongqing Jiangbei Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Chongqing", "Shapingba", "Chongqing Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 天津市
        addBranches("Tianjin", Arrays.asList(
            new BranchInfo("Tianjin", "Heping", "Tianjin Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Tianjin", "Hedong", "Tianjin Hedong Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Tianjin", "Binhai", "Tianjin Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 山西省
        addBranches("Shanxi", Arrays.asList(
            new BranchInfo("Taiyuan", "Yingze", "Taiyuan Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Datong", "Chengqu", "Datong Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Linfen", "Yaodu", "Linfen Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 吉林省
        addBranches("Jilin", Arrays.asList(
            new BranchInfo("Changchun", "Chaoyang", "Changchun Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Jilin", "Chuanying", "Jilin Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Yanji", "Yanji", "Yanji Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 黑龙江省
        addBranches("Heilongjiang", Arrays.asList(
            new BranchInfo("Harbin", "Daoli", "Harbin Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Qiqihar", "Longsha", "Qiqihar Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Daqing", "Ranghulu", "Daqing Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 海南省
        addBranches("Hainan", Arrays.asList(
            new BranchInfo("Haikou", "Longhua", "Haikou Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Sanya", "Jiyang", "Sanya Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Danzhou", "Nada", "Danzhou Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 云南省
        addBranches("Yunnan", Arrays.asList(
            new BranchInfo("Kunming", "Wuhua", "Kunming Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Dali", "Dali", "Dali Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Qujing", "Qilin", "Qujing Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 贵州省
        addBranches("Guizhou", Arrays.asList(
            new BranchInfo("Guiyang", "Yunyan", "Guiyang Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Zunyi", "Honghuagang", "Zunyi Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Anshun", "Xixiu", "Anshun Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 甘肃省
        addBranches("Gansu", Arrays.asList(
            new BranchInfo("Lanzhou", "Chengguan", "Lanzhou Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Tianshui", "Qinzhou", "Tianshui Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Jiayuguan", "Xiongguan", "Jiayuguan Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 青海省
        addBranches("Qinghai", Arrays.asList(
            new BranchInfo("Xining", "Chengdong", "Xining Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Haidong", "Ledu", "Haidong Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Geermu", "Geermu", "Geermu Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 台湾省
        addBranches("Taiwan", Arrays.asList(
            new BranchInfo("Taipei", "Zhongzheng", "Taipei Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Kaohsiung", "Qianjin", "Kaohsiung Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Taichung", "Xitun", "Taichung Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 内蒙古自治区
        addBranches("Inner Mongolia", Arrays.asList(
            new BranchInfo("Hohhot", "Huimin", "Hohhot Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Baotou", "Kundulun", "Baotou Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Chifeng", "Hongshan", "Chifeng Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 新疆维吾尔自治区
        addBranches("Xinjiang", Arrays.asList(
            new BranchInfo("Urumqi", "Tianshan", "Urumqi Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Kashgar", "Kashgar", "Kashgar Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Korla", "Korla", "Korla Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 西藏自治区
        addBranches("Tibet", Arrays.asList(
            new BranchInfo("Lhasa", "Chengguan", "Lhasa Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Shigatse", "Sangzhuzi", "Shigatse Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Nyingchi", "Bayi", "Nyingchi Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 广西壮族自治区
        addBranches("Guangxi", Arrays.asList(
            new BranchInfo("Nanning", "Qingxiu", "Nanning Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Guilin", "Xiufeng", "Guilin Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Liuzhou", "Chengzhong", "Liuzhou Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 宁夏回族自治区
        addBranches("Ningxia", Arrays.asList(
            new BranchInfo("Yinchuan", "Xingqing", "Yinchuan Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Shizuishan", "Dawukou", "Shizuishan Destination Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Wuzhong", "Litong", "Wuzhong Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 香港特别行政区
        addBranches("Hong Kong", Arrays.asList(
            new BranchInfo("Hong Kong", "Central", "Hong Kong Central Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Hong Kong", "Kowloon", "Hong Kong Kowloon Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Hong Kong", "New Territories", "Hong Kong Transfer Station", BranchType.TRANSFER_STATION)
        ));
        
        // 澳门特别行政区
        addBranches("Macau", Arrays.asList(
            new BranchInfo("Macau", "Macau Peninsula", "Macau Peninsula Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Macau", "Taipa", "Macau Taipa Branch", BranchType.DESTINATION_BRANCH),
            new BranchInfo("Macau", "Coloane", "Macau Transfer Station", BranchType.TRANSFER_STATION)
        ));
    }
    
    private static void addBranches(String province, List<BranchInfo> branches) {
        PROVINCE_BRANCHES.put(province, branches);
    }
    
    /**
     * 根据省份获取可用的网点信息（支持大小写不敏感）
     */
    public static List<BranchInfo> getBranchesByProvince(String province) {
        String normalizedProvince = normalizeProvinceName(province);
        return PROVINCE_BRANCHES.getOrDefault(normalizedProvince, new ArrayList<>());
    }
    
    /**
     * 检查省份是否支持（支持大小写不敏感）
     */
    public static boolean isProvinceSupported(String province) {
        String normalizedProvince = normalizeProvinceName(province);
        return PROVINCE_BRANCHES.containsKey(normalizedProvince);
    }
    
    /**
     * 标准化省份名称（首字母大写，其余小写）
     * 支持多词省份名称（如 "Inner Mongolia", "Hong Kong"）
     */
    private static String normalizeProvinceName(String province) {
        if (province == null || province.trim().isEmpty()) {
            return province;
        }
        String trimmed = province.trim();
        
        // 处理多词省份名称（如 "Inner Mongolia", "Hong Kong"）
        if (trimmed.contains(" ")) {
            String[] words = trimmed.split("\\s+");
            StringBuilder normalized = new StringBuilder();
            for (int i = 0; i < words.length; i++) {
                if (i > 0) normalized.append(" ");
                String word = words[i];
                if (!word.isEmpty()) {
                    normalized.append(word.substring(0, 1).toUpperCase())
                              .append(word.substring(1).toLowerCase());
                }
            }
            return normalized.toString();
        }
        
        // 单词省份名称：首字母大写，其余小写
        return trimmed.substring(0, 1).toUpperCase() + trimmed.substring(1).toLowerCase();
    }
    
    /**
     * 获取标准化的省份名称（用于显示和匹配）
     */
    public static String getNormalizedProvinceName(String province) {
        return normalizeProvinceName(province);
    }
    
    /**
     * 获取所有支持的省份列表
     */
    public static List<String> getSupportedProvinces() {
        return new ArrayList<>(PROVINCE_BRANCHES.keySet());
    }
    
    /**
     * 网点信息内部类
     */
    public static class BranchInfo {
        private final String province;
        private final String city;
        private final String branchName;
        private final BranchType branchType;
        
        public BranchInfo(String province, String city, String branchName, BranchType branchType) {
            this.province = province;
            this.city = city;
            this.branchName = branchName;
            this.branchType = branchType;
        }
        
        public String getProvince() {
            return province;
        }
        
        public String getCity() {
            return city;
        }
        
        public String getBranchName() {
            return branchName;
        }
        
        public BranchType getBranchType() {
            return branchType;
        }
        
        public Branch createBranch(String branchId, Address address, int capacity) {
            return new Branch(branchId, branchName, address, branchType, capacity);
        }
    }
}

