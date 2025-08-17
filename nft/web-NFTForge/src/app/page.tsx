'use client'
import "./page.css"
import {Button, Card, Checkbox, Flex, Form, FormProps, GetProp, Input, message, Upload, UploadProps} from "antd";
import {useEffect, useLayoutEffect, useRef, useState} from "react";
import {LoadingOutlined, PlusOutlined} from "@ant-design/icons";

type FileType = Parameters<GetProp<UploadProps, 'beforeUpload'>>[0];
import {ConnectButton} from '@rainbow-me/rainbowkit';
import {useAccount, useContractWrite, useWriteContract} from "wagmi";
import axios from "axios";
import myNFTABI from "./abi/myNFT.json";

const getBase64 = (img: FileType, callback: (url: string) => void) => {
    const reader = new FileReader();
    console.log("img=========", img)
    reader.addEventListener('load', () => callback(reader.result as string));
    reader.readAsDataURL(img);
};

const beforeUpload = (file: FileType) => {
    const isJpgOrPng = file.type === 'image/jpeg' || file.type === 'image/png';
    if (!isJpgOrPng) {
        message.error('You can only upload JPG/PNG file!');
    }
    const isLt2M = file.size / 2024 / 2024 < 2;
    if (!isLt2M) {
        message.error('Image must smaller than 4MB!');
    }
    return isJpgOrPng && isLt2M;
};

function App() {
    const {address, isConnected} = useAccount();
    const {writeContract, isPending} = useWriteContract()
    const ws = useRef<WebSocket | null>(null);
    const [msg, setMsg] = useState([]);
    const uploadUrl = `http://127.0.0.1:8080/erc721/upload?address=${address || 'default'}`;
    useEffect(() => {
        if (isConnected) {
            console.log("我这执行了")
            //启动
                ws.current = new WebSocket('ws://localhost:8080/wsErc721?address='+address);
                ws.current.onmessage = e => {
                    console.log(e.data);
                    setMsg(prevMsg => [e.data, ...prevMsg]); // 新消息在前
                    console.log("msg", msg)
                };
                return () => {
                    ws.current?.close();
                };
        }
    }, [isConnected]);

    const [loading, setLoading] = useState(false);
    const [imageUrl, setImageUrl] = useState<string>();
    const [responseUrl, setResponseUrl] = useState<string>("")
    const [ipfsURL, setIpfsURL] = useState(false);

    const handleChange: UploadProps['onChange'] = (info) => {
        if (info.file.status === 'uploading') {
            setLoading(true);
            return;
        }
        if (info.file.status === 'done') {
            debugger
            const responseUrl = info.file.response?.url;
            setResponseUrl(responseUrl);
            console.log("responseUrl", responseUrl)
            // Get this url from response in real world.
            getBase64(info.file.originFileObj as FileType, (url) => {
                setLoading(false);
                setImageUrl(url);
            });
        }
    };

    const uploadButton = (
        <Button style={{
            border: 0, background: 'none', display: "flex", flexDirection: "column",
            alignItems: "center"
        }} type="button">
            {loading ? <LoadingOutlined/> : <PlusOutlined/>}
            <div style={{marginTop: 8}}>Upload</div>
        </Button>
    );
    type FieldType = {
        NFTname?: string;
        NFTDescription?: string;
        imageUrl?: string;
    };

    const onFinish: FormProps<FieldType>['onFinish'] = async (values) => {
        if (responseUrl === "") {
            message.error("请上传图片")
            return;
        }
        values.imageUrl = responseUrl;
        console.log('Success:', values);
        //    发送post 请求构造nft
        // 2. 发送POST请求
        const response = await axios.post(
            'http://127.0.0.1:8080/erc721/mint?address='+address, // 你的Java后端接口
            values,
            {
                headers: {
                    'Content-Type': 'application/json',
                }
            }
        );
        console.log(response.data.ipfs)
        if (response.data.status === "success") {
            setIpfsURL(response.data.ipfs);
            message.success("铸造成功")

        } else {
            message.error("铸成失败")
        }

    };

    const onFinishFailed: FormProps<FieldType>['onFinishFailed'] = (errorInfo) => {
        console.log('Failed:', errorInfo);
    };
    const resetcasting = () => {
        setIpfsURL(false);
        setImageUrl(undefined);
        setResponseUrl("");
        setLoading(false);
    }
    const tailLayout = {
        wrapperCol: {offset: 8, span: 16},
    };
    //  转入当前账号
    const transferAccount = async () => {
        console.log(myNFTABI)
        if (!isConnected) {
            //   连接钱包
            message.success("请点击连接钱包")
            return
        }
        const hash = await writeContract({
            address: process.env.NEXT_PUBLIC_Address,
            abi: myNFTABI,
            functionName: 'safeMint',
            args: [address, ipfsURL],
        })


    }
    // 未连接时的遮罩层
    const overlayStyle = {
        position: 'absolute',
        top: 0,
        left: 0,
        right: 0,
        bottom: 0,
        background: 'rgba(0, 0, 0, 0.5)',
        display: 'flex',
        justifyContent: 'center',
        alignItems: 'center',
        zIndex: 1,
        borderRadius: '8px' // 保持和 Card 相同的圆角
    };

    return (
        <div className="all">
            <ConnectButton/>
            <div className={"title"}>NFT铸造</div>
            <div className={"CardContainer"}>
                <Card className={"Card"}>
                    <Flex gap="middle" wrap className={"upload"}>
                        <Upload
                            name="avatar"
                            listType="picture-card"
                            className="avatar-uploader "
                            showUploadList={false}
                            action= {uploadUrl}
                            beforeUpload={beforeUpload}
                            onChange={handleChange}
                            style={{
                                width: '320px',
                                height: '320px',  // 调整高度
                            }}
                        >
                            {imageUrl ? <img src={imageUrl} alt="avatar" style={{
                                width: '100%',
                                height: '101%',
                                borderRadius: '8px', // 添加圆角
                                objectFit: 'cover'
                            }}/> : uploadButton}

                        </Upload>
                    </Flex>

                    <Form
                        name="basic"
                        labelCol={{span: 8}}
                        wrapperCol={{span: 16}}
                        style={{maxWidth: 600}}
                        initialValues={{remember: true}}
                        onFinish={onFinish}
                        onFinishFailed={onFinishFailed}
                        autoComplete="off"
                    >

                        <Form.Item<FieldType>
                            label="NFT名称 "
                            name="NFTname"
                            rules={[{required: true, message: '请填写nft名称'}]}

                        >
                            <Input disabled={ipfsURL}/>
                        </Form.Item>

                        <Form.Item<FieldType>
                            label="NFT详细信息"
                            name="NFTDescription"
                            rules={[{required: true, message: '请填写详细信息'}]}
                        >
                            <Input disabled={ipfsURL}/>
                        </Form.Item>


                        {
                            !ipfsURL ? <Form.Item label={null}>
                                    <Button type="primary" htmlType="submit">
                                        铸造nft
                                    </Button>
                                </Form.Item> :
                                <Form.Item {...tailLayout}>
                                    <div style={{display: "flex", justifyContent: "space-between"}}>
                                        <Button type="primary" htmlType="submit" onClick={(e) => {
                                            e.preventDefault();
                                            transferAccount()
                                        }}>
                                            {isPending ? '铸造中...' : '转入当前账号'}
                                        </Button>
                                        <Button style={{marginLeft: "20px"}} type="primary" htmlType="submit"
                                                onClick={(e) => {
                                                    e.preventDefault();
                                                    resetcasting()
                                                }}>
                                            重新铸造
                                        </Button>
                                    </div>

                                </Form.Item>
                        }
                    </Form>
                </Card>

                <Card title="实时铸造日志" variant="borderless" style={{ width: 500, marginLeft: 20 }}>
                    {isConnected ? (
                        <div style={{
                            maxHeight: 500,
                            overflowY: 'auto',
                            paddingRight: 8
                        }}>
                            {msg.map((log, index) => (
                                <pre
                                    key={index}
                                    style={{
                                        margin: '0 0 12px 0',
                                        padding: 8,
                                        background: index % 2 === 0 ? '#fafafa' : 'white',
                                        borderRadius: 4,
                                        whiteSpace: 'pre-wrap'
                                    }}
                                >
          {log}
        </pre>
                            ))}
                        </div>
                    ) : (
                        <div style={{ textAlign: 'center', padding: 20 }}>
                            请连接钱包查看铸造日志
                        </div>
                    )}
                </Card>
            </div>

        </div>

    )
}

export default App
