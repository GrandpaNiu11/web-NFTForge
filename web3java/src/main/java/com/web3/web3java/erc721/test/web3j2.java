package com.web3.web3java.erc721.test;

import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.EthCall;
import org.web3j.protocol.http.HttpService;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;

public class web3j2 {
//    获取参数返回值
    public static void main(String[] args) {
        // 配置 Web3j，连接到 Sepolia 网络
        Web3j web3j = Web3j.build(new HttpService("https://api.zan.top/node/v1/eth/sepolia/23596dbb95954638bc4b8115022c1271"));

        try {
            // 定义 tokenId() 函数调用
            Function function = new Function(
                    "tokenId", // 函数名称
                    Collections.emptyList(), // 无输入参数
                    Arrays.asList(new TypeReference<Uint256>() {}) // 输出类型 Uint256
            );
            String encodedFunction = FunctionEncoder.encode(function);

            // 调用合约
            EthCall ethCall = web3j.ethCall(
                    org.web3j.protocol.core.methods.request.Transaction.createEthCallTransaction(
                            null, // 无需发送者地址，仅查询
                            "0xf5F6B6739Dd2484aA9052B5a590930a4f8588f01", // 合约地址
                            encodedFunction
                    ),
                    DefaultBlockParameterName.LATEST
            ).send();

            // 解码返回值
            java.util.List<Type> results = FunctionReturnDecoder.decode(ethCall.getValue(), function.getOutputParameters());
            BigInteger tokenId = (BigInteger) results.get(0).getValue();
            System.out.println("Current tokenId: " + tokenId);

        } catch (Exception e) {
            System.err.println("查询失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            web3j.shutdown();
        }
    }
}
