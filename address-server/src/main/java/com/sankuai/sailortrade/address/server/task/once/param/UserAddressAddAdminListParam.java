package com.sankuai.sailortrade.address.server.task.once.param;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : panzm
 * Created on 2023/6/12
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAddressAddAdminListParam {
    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 文件路径
     */
    private String errorFilePath;
}
