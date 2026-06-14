import { Tag, Card, Space, Typography, Steps, Divider, Alert, Modal } from 'antd';
import React, { useState } from 'react';
import { PageContainer } from '@ant-design/pro-layout';
import type { ProColumns } from '@ant-design/pro-table';
import ProTable from '@ant-design/pro-table';
import { request } from 'umi';
import { QuestionCircleOutlined, CheckCircleOutlined, CloseCircleOutlined } from '@ant-design/icons';

const { Text, Paragraph } = Typography;

// 接入指南内容
const guideContent: Record<string, React.ReactNode> = {
  wechat: (
    <Space direction="vertical" style={{ width: '100%' }}>
      <Alert
        message="微信支付参数配置在 .env 文件中，不在管理后台编辑"
        type="info"
        showIcon
        style={{ marginBottom: 16 }}
      />
      <Steps direction="vertical" size="small" current={-1}>
        <Steps.Step title="申请微信支付商户号" description="登录微信支付官网，注册商户账号，完成企业认证。" />
        <Steps.Step title="下载 API 证书" description="在商户平台 -> API安全 -> 申请API证书，下载 apiclient_key.pem 和 apiclient_cert.pem。" />
        <Steps.Step title="配置 APIv3 密钥" description="在商户平台设置 APIv3 密钥（32位随机字符串），用于回调通知的解密。" />
        <Steps.Step title="配置 .env 文件" description="在项目 deploy/.env 文件中填写 WX_PAY_APPID、WX_PAY_MCHID、WX_PAY_APIV3KEY 等参数。" />
        <Steps.Step title="放置证书文件" description="将证书文件放到 deploy/cert/ 目录下，重新构建部署。" />
      </Steps>
      <Divider />
      <Paragraph>
        <Text type="secondary">详细配置说明请查看 docs/部署指南.md</Text>
      </Paragraph>
    </Space>
  ),
  alipay: (
    <Space direction="vertical" style={{ width: '100%' }}>
      <Alert message="当前系统未接入支付宝支付" type="warning" showIcon />
    </Space>
  ),
  tonglian: (
    <Space direction="vertical" style={{ width: '100%' }}>
      <Alert message="当前系统未接入通联支付" type="warning" showIcon />
    </Space>
  ),
  lakala: (
    <Space direction="vertical" style={{ width: '100%' }}>
      <Alert message="当前系统未接入拉卡拉支付" type="warning" showIcon />
    </Space>
  ),
};

interface PayConfigItem {
  id: number;
  platform: string;
  name: string;
  enabled: number;
  appId: string;
  mchId: string;
  notifyUrl: string;
  refundUrl: string;
  sort: number;
  remark: string;
}

const PayConfigPage: React.FC = () => {
  const [guideModalVisible, handleGuideModalVisible] = useState<boolean>(false);
  const [guidePlatform, setGuidePlatform] = useState<string>('wechat');

  // API 请求封装
  const listPayConfigs = async () => {
    const res = await request('/dev/payment/config/list', { method: 'GET' });
    if (res.code === 200) {
      return { data: res.data || [], success: true, total: (res.data || []).length };
    }
    return { data: [], success: false };
  };

  const columns: ProColumns<PayConfigItem>[] = [
    {
      title: '平台名称',
      dataIndex: 'name',
      render: (_, record) => (
        <Space>
          <Tag color={record.platform === 'wechat' ? 'green' : 'default'}>
            {record.name}
          </Tag>
          {record.platform === 'wechat' && <Tag color="gold">推荐</Tag>}
        </Space>
      ),
    },
    {
      title: '平台标识',
      dataIndex: 'platform',
    },
    {
      title: '启用状态',
      dataIndex: 'enabled',
      render: (_, record) => (
        record.enabled === 1 ? (
          <Space>
            <CheckCircleOutlined style={{ color: '#52c41a' }} />
            <Text type="success">已启用</Text>
          </Space>
        ) : (
          <Space>
            <CloseCircleOutlined style={{ color: '#ff4d4f' }} />
            <Text type="danger">未启用</Text>
          </Space>
        )
      ),
    },
    {
      title: 'AppID',
      dataIndex: 'appId',
      ellipsis: true,
      render: (text) => text || '-',
    },
    {
      title: '商户号',
      dataIndex: 'mchId',
      ellipsis: true,
      render: (text) => text || '-',
    },
    {
      title: '回调地址',
      dataIndex: 'notifyUrl',
      ellipsis: true,
      render: (text) => text || '-',
    },
    {
      title: '备注',
      dataIndex: 'remark',
      ellipsis: true,
    },
    {
      title: '操作',
      valueType: 'option',
      render: (_, record) => [
        <a
          key="guide"
          onClick={() => {
            setGuidePlatform(record.platform);
            handleGuideModalVisible(true);
          }}
        >
          <QuestionCircleOutlined /> 接入指南
        </a>,
      ],
    },
  ];

  return (
    <PageContainer>
      <Alert
        message="支付参数配置说明"
        description="微信支付参数通过 .env / application-docker.yml 文件配置，不在管理后台编辑。修改 .env 后需重新构建部署才能生效。"
        type="info"
        showIcon
        style={{ marginBottom: 16 }}
      />
      <ProTable<PayConfigItem>
        headerTitle="支付平台配置"
        rowKey="id"
        search={false}
        toolBarRender={() => [
          <a
            key="guide"
            onClick={() => {
              setGuidePlatform('wechat');
              handleGuideModalVisible(true);
            }}
          >
            <QuestionCircleOutlined /> 微信支付接入指南
          </a>,
        ]}
        request={listPayConfigs}
        columns={columns}
        pagination={false}
      />

      {/* 接入指南弹窗 */}
      <Modal
        title="接入指南"
        visible={guideModalVisible}
        onCancel={() => handleGuideModalVisible(false)}
        footer={null}
        width={600}
      >
        <Card bordered={false}>{guideContent[guidePlatform] || guideContent.wechat}</Card>
      </Modal>
    </PageContainer>
  );
};

export default PayConfigPage;
