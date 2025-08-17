package com.web3.web3java.erc721.test;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.web3.web3java.erc721.token.Erc721;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.RawTransaction;
import org.web3j.crypto.TransactionEncoder;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.RemoteFunctionCall;
import org.web3j.protocol.core.methods.request.Transaction;
import org.web3j.protocol.core.methods.response.EthCall;
import org.web3j.protocol.core.methods.response.EthGasPrice;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.gas.DefaultGasProvider;
import org.web3j.tx.gas.StaticGasProvider;
import org.web3j.utils.Numeric;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.ExecutionException;

public class wen3j1 {
//    调用合约
    public static void main(String[] args) throws IOException, ExecutionException, InterruptedException {
        Web3j web3j = Web3j.build(new HttpService("HTTP://127.0.0.1:8565"));
        Credentials credentials = Credentials.create("0x59c5c60b9b7926d6f3981e0a4e6cbe2aea25d72de569185f104008c6fe5b791c");
        BigInteger chainId = BigInteger.valueOf(1337); // Sepolia 链 ID
        callContract(web3j, credentials, "0x29F2FA0Dbb9aA7C1802DcF854B5f7441e5A9F50b", chainId, "0xb331c4e28e7be90bDb4c7d8DfA1C661B2b99B9d4");
        web3j.shutdown();
    }


    private static void handleError(Exception e) {
        System.err.println("\n!!! 交易异常 !!!");
        e.printStackTrace();

        // 特殊处理Gas不足错误
        if (e.getMessage().contains("out of gas")) {
            System.err.println("解决方案：增加GAS_LIMIT至200万以上");
        }
    }
    /**
     * 查询账户下NFT数量和uri等信息
     *
     * @param web3
     * @param contractAddress
     * @throws ExecutionException
     * @throws InterruptedException
     */
    private static void queryNFTInfo(Web3j web3, String contractAddress)
            throws InterruptedException, ExecutionException {
        // 查询账户下NFT数量
        Function function = new Function("balanceOf",
                Arrays.asList(new Address("0x000000000000000000000000000000000000dead"), new Uint256(10000)),
                Collections.emptyList());
        String encodedFunction = FunctionEncoder.encode(function);
        EthCall response = null;
        response = web3.ethCall(Transaction.createEthCallTransaction("0x4797A444f34C26e71803A1d98D5031a3cAE70650",
                contractAddress, encodedFunction), DefaultBlockParameterName.LATEST).sendAsync().get();
        String value = response.getValue();
        System.out.println("账户下NFT数量:" + new BigInteger(value.substring(2), 16));

        // 查询账户下NFT uri
        function = new Function("uri", Arrays.asList(new Uint256(10000)), Collections.emptyList());
        encodedFunction = FunctionEncoder.encode(function);
        response = web3.ethCall(Transaction.createEthCallTransaction("0x4797A444f34C26e71803A1d98D5031a3cAE70650",
                contractAddress, encodedFunction), DefaultBlockParameterName.LATEST).sendAsync().get();
        value = response.getValue();
        System.out.println("账户下NFT uri:" + new String(Numeric.hexStringToByteArray(value.substring(2))));
    }

    /**
     * 调用合约
     *
     * @param web3
     * @param credentials
     * @param contractAddress
     * @param chainId
     * @throws IOException
     * @throws InterruptedException
     * @throws ExecutionException
     */
    private static void callContract(Web3j web3, Credentials credentials, String contractAddress, BigInteger chainId,String address)
            throws IOException, InterruptedException, ExecutionException {
        // 获取nonce，交易笔数
        BigInteger nonce = web3
                .ethGetTransactionCount(credentials.getAddress(), DefaultBlockParameterName.LATEST)
                .send().getTransactionCount();

        // 手续费
        EthGasPrice ethGasPrice = web3.ethGasPrice().sendAsync().get();
        BigInteger gasPrice = ethGasPrice.getGasPrice();
        BigInteger gasLimit = BigInteger.valueOf(500000L);


        Function function = new Function("safeMint",
                Arrays.asList(new Address(address)),Collections.emptyList());

        // 创建合约交易对象
        String encodedFunction = FunctionEncoder.encode(function);
        RawTransaction rawTransaction = RawTransaction.createTransaction(nonce, gasPrice, gasLimit, contractAddress,
                encodedFunction);

        // 签名Transaction，这里要对交易做签名
        byte[] signMessage = TransactionEncoder.signMessage(rawTransaction, chainId.longValue(), credentials);
        String hexValue = Numeric.toHexString(signMessage);
        // 发送交易
        EthSendTransaction ethSendTransaction = web3.ethSendRawTransaction(hexValue).sendAsync().get();
        Gson gson = new Gson();
        String tx = gson.toJson(ethSendTransaction);
        JsonObject jo = JsonParser.parseString(tx).getAsJsonObject();
        String txHash = jo.get("result").getAsString();
        System.out.println("调用合约交易hash值:" + txHash);
    }
}
