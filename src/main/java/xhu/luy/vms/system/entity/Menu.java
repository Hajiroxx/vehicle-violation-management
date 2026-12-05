package xhu.luy.vms.system.entity;

import java.util.ArrayList;
import java.util.List;

/** 菜单。parentId 为 0 的是一级菜单；带 children 的是菜单组。 */
public class Menu {

    private Long id;
    private Long parentId;
    private String name;
    private String url;
    private String icon;
    /** 权限标识，@RequireMenu 里写的就是它 */
    private String permKey;
    private Integer sortOrder;
    private List<Menu> children = new ArrayList<>();

    public boolean isGroup() {
        return !children.isEmpty();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getPermKey() {
        return permKey;
    }

    public void setPermKey(String permKey) {
        this.permKey = permKey;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public List<Menu> getChildren() {
        return children;
    }

    public void setChildren(List<Menu> children) {
        this.children = children;
    }
}
