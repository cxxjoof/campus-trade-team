package com.example.campustrade.service.impl;

import com.example.campustrade.common.ResultCode;
import com.example.campustrade.common.UserContext;
import com.example.campustrade.dto.ProductCreateDTO;
import com.example.campustrade.dto.ProductQueryDTO;
import com.example.campustrade.dto.ProductUpdateDTO;
import com.example.campustrade.entity.AdminLog;
import com.example.campustrade.entity.Category;
import com.example.campustrade.entity.Product;
import com.example.campustrade.exception.BusinessException;
import com.example.campustrade.mapper.AdminLogMapper;
import com.example.campustrade.mapper.CategoryMapper;
import com.example.campustrade.mapper.ProductMapper;
import com.example.campustrade.service.ProductService;
import com.example.campustrade.vo.ProductDetailVO;
import com.example.campustrade.vo.ProductVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProductServiceImpl implements ProductService {

    private static final Set<String> CONDITION_LEVELS = new HashSet<>(
            Arrays.asList("new", "almost_new", "good", "normal", "old"));

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final AdminLogMapper adminLogMapper;

    public ProductServiceImpl(ProductMapper productMapper,
                              CategoryMapper categoryMapper,
                              AdminLogMapper adminLogMapper) {
        this.productMapper = productMapper;
        this.categoryMapper = categoryMapper;
        this.adminLogMapper = adminLogMapper;
    }

    @Override
    public ProductVO create(Integer sellerId, ProductCreateDTO dto) {
        validateCreate(dto);
        Category category = requireEnabledCategory(dto.getCategoryId());

        Product product = new Product();
        product.setSellerId(sellerId);
        product.setCategoryId(category.getId());
        product.setName(dto.getName().trim());
        product.setDescription(trimToNull(dto.getDescription()));
        product.setPrice(dto.getPrice());
        product.setImageUrl(trimToNull(dto.getImageUrl()));
        product.setConditionLevel(resolveConditionLevel(dto.getConditionLevel()));
        product.setStatus("on_sale");
        product.setViewCount(0);
        productMapper.insert(product);
        return requireDetail(product.getId());
    }

    @Override
    public List<ProductVO> listOnSale(Integer categoryId) {
        ProductQueryDTO query = new ProductQueryDTO();
        query.setStatus("on_sale");
        query.setCategoryId(categoryId);
        return productMapper.selectList(query);
    }

    @Override
    public List<ProductVO> search(ProductQueryDTO query) {
        if (query == null) {
            query = new ProductQueryDTO();
        }
        query.setStatus("on_sale");
        return productMapper.selectList(query);
    }

    @Override
    public ProductDetailVO getDetail(Integer id, boolean incrementView) {
        Product product = requireProduct(id);
        if (!"on_sale".equals(product.getStatus()) && !canViewNonPublic(product)) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        if (incrementView && "on_sale".equals(product.getStatus())) {
            productMapper.incrementViewCount(id);
        }
        return requireDetail(id);
    }

    @Override
    public List<ProductVO> listMyProducts(Integer sellerId) {
        return productMapper.selectBySellerId(sellerId);
    }

    @Override
    public ProductVO update(Integer sellerId, Integer productId, ProductUpdateDTO dto) {
        Product product = requireProduct(productId);
        assertOwner(sellerId, product);
        assertEditable(product);

        if (dto.getCategoryId() != null) {
            requireEnabledCategory(dto.getCategoryId());
            product.setCategoryId(dto.getCategoryId());
        }
        if (StringUtils.hasText(dto.getName())) {
            product.setName(dto.getName().trim());
        }
        if (dto.getDescription() != null) {
            product.setDescription(trimToNull(dto.getDescription()));
        }
        if (dto.getPrice() != null) {
            validatePrice(dto.getPrice());
            product.setPrice(dto.getPrice());
        }
        if (dto.getImageUrl() != null) {
            product.setImageUrl(trimToNull(dto.getImageUrl()));
        }
        if (StringUtils.hasText(dto.getConditionLevel())) {
            product.setConditionLevel(resolveConditionLevel(dto.getConditionLevel()));
        }
        productMapper.update(product);
        return requireDetail(productId);
    }

    @Override
    public void offShelf(Integer sellerId, Integer productId) {
        Product product = requireProduct(productId);
        assertOwner(sellerId, product);
        if (!"on_sale".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.PRODUCT_STATUS_ERROR);
        }
        productMapper.updateStatus(productId, "off_shelf");
    }

    @Override
    public void deleteBySeller(Integer sellerId, Integer productId) {
        Product product = requireProduct(productId);
        assertOwner(sellerId, product);
        if ("trading".equals(product.getStatus()) || "sold".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.PRODUCT_STATUS_ERROR);
        }
        productMapper.updateStatus(productId, "deleted");
    }

    @Override
    public List<ProductVO> listAllForAdmin(String keyword, String status) {
        ProductQueryDTO query = new ProductQueryDTO();
        query.setKeyword(keyword);
        query.setStatus(status);
        return productMapper.selectList(query);
    }

    @Override
    public void adminOffShelf(Integer productId) {
        Product product = requireProduct(productId);
        if ("deleted".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.PRODUCT_STATUS_ERROR);
        }
        productMapper.updateStatus(productId, "off_shelf");
        writeAdminLog("off_shelf", "product", productId, "下架商品：" + product.getName());
    }

    @Override
    public void adminRestore(Integer productId) {
        Product product = requireProduct(productId);
        if (!"off_shelf".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.PRODUCT_STATUS_ERROR);
        }
        productMapper.updateStatus(productId, "on_sale");
        writeAdminLog("restore", "product", productId, "恢复商品：" + product.getName());
    }

    @Override
    public void adminDelete(Integer productId) {
        Product product = requireProduct(productId);
        if ("trading".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.PRODUCT_STATUS_ERROR);
        }
        productMapper.updateStatus(productId, "deleted");
        writeAdminLog("delete", "product", productId, "删除商品：" + product.getName());
    }

    private Product requireProduct(Integer id) {
        Product product = productMapper.selectById(id);
        if (product == null || "deleted".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        return product;
    }

    private ProductDetailVO requireDetail(Integer id) {
        ProductDetailVO detail = productMapper.selectDetailById(id);
        if (detail == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        return detail;
    }

    private Category requireEnabledCategory(Integer categoryId) {
        if (categoryId == null) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        Category category = categoryMapper.selectById(categoryId);
        if (category == null || !"enabled".equals(category.getStatus())) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        return category;
    }

    private void validateCreate(ProductCreateDTO dto) {
        if (dto == null || !StringUtils.hasText(dto.getName()) || dto.getCategoryId() == null || dto.getPrice() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        validatePrice(dto.getPrice());
    }

    private void validatePrice(Double price) {
        if (price == null || price < 0) {
            throw new BusinessException(ResultCode.PRODUCT_PRICE_ERROR);
        }
    }

    private String resolveConditionLevel(String level) {
        if (!StringUtils.hasText(level)) {
            return "good";
        }
        String value = level.trim();
        if (!CONDITION_LEVELS.contains(value)) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        return value;
    }

    private void assertOwner(Integer sellerId, Product product) {
        if (!product.getSellerId().equals(sellerId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
    }

    private void assertEditable(Product product) {
        if (!"on_sale".equals(product.getStatus()) && !"off_shelf".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.PRODUCT_STATUS_ERROR);
        }
    }

    private boolean canViewNonPublic(Product product) {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            return false;
        }
        return product.getSellerId().equals(userId) || UserContext.isAdmin();
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private void writeAdminLog(String actionType, String targetType, Integer targetId, String content) {
        AdminLog adminLog = new AdminLog();
        adminLog.setAdminId(UserContext.getUserId());
        adminLog.setActionType(actionType);
        adminLog.setTargetType(targetType);
        adminLog.setTargetId(targetId);
        adminLog.setContent(content);
        adminLogMapper.insert(adminLog);
    }
}
