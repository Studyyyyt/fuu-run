import { Button, message, Modal, Switch, Tag, Card, Space, Typography, Steps, Divider } from 'antd';
import React, { useState, useRef } from 'react';
import { PageContainer } from '@ant-design/pro-layout';
import type { ProColumns, ActionType } from '@ant-design/pro-table';
import ProTable from '@ant-design/pro-table';
import { Access, useAccess } from '@umijs/max';
import type { ProFormInstance } from '@ant-design/pro-form';
import { ModalForm, ProFormText, ProFormSelect } from '@ant-design/pro-form';
import { request } from 'umi';
import { QuestionCircleOutlined } from '@ant-design/icons';

const { Text, Paragraph } = Typography;

// 支付平台类型
const platformOptions = [
  { label: '微信支付', value: 'wechat' },
  { label: '支付宝', value: 'alipay' },
  { label: '通联支付', value: 'tonglian' },
  { label: '拉卡拉', value: 'lakala' },
];

// 接入指南内容
const guideContent: Record<string, React.ReactNode> = {
  wechat: (
    <Space direction="vertical" style={{ width: '100%' }}>
      <Steps direction="vertical" size="small" current={-1}>
        <Steps.Step title="申请微信支付商户号" description="登录微信支付官网，注册商户账号，完成企业认证。" />
        <Steps.Step title="下载 API 证书" description="在商户平台 -> API安全 -> 申请API证书，下载 apiclient_key.pem 和 apiclient_cert.pem。" />
        <Steps.Step title="配置 APIv3 密钥" description="在商户平台设置 APIv3 密钥（32位随机字符串），用于回调通知的解密。" />
        <Steps.Step title="填写回调地址" description="配置支付回调地址（如：https://你的域名/notify/payNotify）和退款回调地址。" />
        <Steps.Step title="填写配置并启用" description="在本页面填写 AppID、商户号(mchId)、APIv3密钥、证书路径，保存后启用。" />
      </Steps>
      <Divider />
      <Paragraph>
        <Text type="secondary">提示：证书文件建议放置在服务器指定目录，通过 Docker Volume 挂载到容器内。</Text>
      </Paragraph>
    </Space>
  ),
  alipay: (
    <Space direction="vertical" style={{ width: '100%' }}>
      <Steps direction="vertical" size="small" current={-1}>
        <Steps.Step title="申请支付宝商家账号" description="登录支付宝开放平台，注册商家账号并完成企业认证。" />
        <Steps.Step title="创建应用并签约" description="创建网页/移动应用，签约当面付或手机网站支付产品。" />
        <Steps.Step title="配置应用公钥" description="生成 RSA2 密钥对，上传应用公钥到支付宝开放平台。" />
        <Steps.Step title="获取配置参数" description="记录应用的 AppID、商户PID、应用私钥、支付宝公钥。" />
        <Steps.Step title="填写配置并启用" description="在本页面填写 AppID、商户号、API密钥（应用私钥），保存后启用。" />
      </Steps>
    </Space>
  ),
  tonglian: (
    <Space direction="vertical" style={{ width: '100%' }}>
      <Steps direction="vertical" size="small" current={-1}>
        <Steps.Step title="申请通联支付商户" description="联系通联支付客服，提交企业资质申请商户号。" />
        <Steps.Step title="获取接口配置" description="在通联商户后台获取 AppID、商户号、API密钥。" />
        <Steps.Step title="配置回调地址" description="在通联后台配置支付和退款回调地址。" />
        <Steps.Step title="填写配置并启用" description="在本页面填写相关参数，保存后启用。" />
      </Steps>
    </Space>
  ),
  lakala: (
    <Space direction="vertical" style={{ width: '100%' }}>
      <Steps direction="vertical" size="small" current={-1}>
        <Steps.Step title="申请拉卡拉商户" description="联系拉卡拉客服，提交企业资质申请商户号。" />
        <Steps.Step title="获取接口配置" description="在拉卡拉商户后台获取 AppID、商户号、API密钥。" />
        <Steps.Step title="配置回调地址" description="在拉卡拉后台配置支付和退款回调地址。" />
        <Steps.Step title="填写配置并启用" description="在本页面填写相关参数，保存后启用。" />
      </Steps>
    </Space>
  ),
};

interface PayConfigItem {
  id: number;
  platform: string;
  platformName: string;
  enabled: number;
  appId: string;
  mchId: string;
  apiKey: string;
  apiV3Key: string;
  privateKeyPath: string;
  privateCertPath: string;
  notifyUrl: string;
  refundUrl: string;
  sortOrder: number;
  remark: string;
  createTime: string;
  updateTime: string;
}

const PayConfigPage: React.FC = () => {
  const [updateModalVisible, handleUpdateModalVisible] = useState<boolean>(false);
  const [guideModalVisible, handleGuideModalVisible] = useState<boolean>(false);
  const [currentRow, setCurrentRow] = useState<PayConfigItem | undefined>();
  const [guidePlatform, setGuidePlatform] = useState<string>('wechat');

  const actionRef = useRef<ActionType>();
  const formRef = useRef<ProFormInstance>();
  const access = useAccess();

  // API 请求封装
  const listPayConfigs = async () => {
    const res = await request('/dev/payment/config/list', { method: 'GET' });
    if (res.code === 200) {
      return { data: res.data || [], success: true, total: (res.data || []).length };
    }
    return { data: [], success: false };
  };

  const updatePayConfig = async (data: Partial<PayConfigItem>) => {
    const res = await request('/dev/payment/config', { method: 'PUT', data });
    return res;
  };

  const toggleEnabled = async (id: number) => {
    const res = await request(`/dev/payment/config/toggle/${id}`, { method: 'PUT' });
    if (res.code === 200) {
      message.success('状态切换成功');
      actionRef.current?.reload();
    } else {
      message.error(res.msg || '操作失败');
    }
  };

  const columns: ProColumns<PayConfigItem>[] = [
    {
      title: 'ID',
      dataIndex: 'id',
      hideInTable: true,
    },
    {
      title: '平台名称',
      dataIndex: 'platformName',
      render: (_, record) => (
        <Space>
          <Tag color={record.platform === 'wechat' ? 'green' : 'blue'}>
            {record.platformName}
          </Tag>
          {record.platform === 'wechat' && <Tag color="gold">推荐</Tag>}
        </Space>
      ),
    },
    {
      title: '平台标识',
      dataIndex: 'platform',
      hideInSearch: true,
    },
    {
      title: '启用状态',
      dataIndex: 'enabled',
      valueType: 'select',
      valueEnum: {
        0: { text: '禁用', status: 'Error' },
        1: { text: '启用', status: 'Success' },
      },
      render: (_, record) => (
        <Switch
          checked={record.enabled === 1}
          onChange={() => toggleEnabled(record.id)}
          disabled={!access.hasPerms('payment:config:edit')}
        />
      ),
    },
    {
      title: '商户号',
      dataIndex: 'mchId',
      ellipsis: true,
      hideInSearch: true,
      render: (text) => text || '-',
    },
    {
      title: '回调地址',
      dataIndex: 'notifyUrl',
      ellipsis: true,
      hideInSearch: true,
      render: (text) => text || '-',
    },
    {
      title: '排序',
      dataIndex: 'sortOrder',
      hideInSearch: true,
      sorter: (a, b) => a.sortOrder - b.sortOrder,
    },
    {
      title: '备注',
      dataIndex: 'remark',
      ellipsis: true,
      hideInSearch: true,
    },
    {
      title: '操作',
      valueType: 'option',
      render: (_, record) => [
        <Access key="edit" accessible={access.hasPerms('payment:config:edit')}>
          <a
            onClick={() => {
              setCurrentRow(record);
              handleUpdateModalVisible(true);
            }}
          >
            编辑
          </a>
        </Access>,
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
      <ProTable<PayConfigItem>
        headerTitle="支付平台配置"
        actionRef={actionRef}
        rowKey="id"
        search={false}
        toolBarRender={() => [
          <Button
            key="guide"
            onClick={() => {
              setGuidePlatform('wechat');
              handleGuideModalVisible(true);
            }}
          >
            <QuestionCircleOutlined /> 微信支付接入指南
          </Button>,
        ]}
        request={listPayConfigs}
        columns={columns}
        pagination={false}
      />

      {/* 编辑弹窗 */}
      <ModalForm
        title={`编辑配置 - ${currentRow?.platformName || ''}`}
        width="600px"
        visible={updateModalVisible}
        onVisibleChange={handleUpdateModalVisible}
        formRef={formRef}
        initialValues={currentRow}
        onFinish={async (values) => {
          const data = { ...currentRow, ...values };
          const res = await updatePayConfig(data);
          if (res.code === 200) {
            message.success('保存成功');
            handleUpdateModalVisible(false);
            actionRef.current?.reload();
            return true;
          }
          message.error(res.msg || '保存失败');
          return false;
        }}
      >
        <ProFormText name="id" hidden />
        <ProFormSelect
          name="platform"
          label="平台标识"
          options={platformOptions}
          disabled
          rules={[{ required: true }]}
        />
        <ProFormText name="platformName" label="平台名称" rules={[{ required: true }]} />
        <ProFormText name="appId" label="AppID" placeholder="应用ID（如微信小程序appid）" />
        <ProFormText name="mchId" label="商户号" placeholder="支付商户号" />
        <ProFormText.Password name="apiKey" label="API密钥" placeholder="API密钥或应用私钥" />
        <ProFormText.Password name="apiV3Key" label="APIv3密钥" placeholder="仅微信支付需要" />
        <ProFormText name="privateKeyPath" label="私钥证书路径" placeholder="如：classpath:cert/apiclient_key.pem" />
        <ProFormText name="privateCertPath" label="公钥证书路径" placeholder="如：classpath:cert/apiclient_cert.pem" />
        <ProFormText name="notifyUrl" label="支付回调地址" placeholder="如：https://域名/notify/payNotify" />
        <ProFormText name="refundUrl" label="退款回调地址" placeholder="如：https://域名/notify/refundNotify" />
        <ProFormText name="remark" label="备注" />
      </ModalForm>

      {/* 接入指南弹窗 */}
      <Modal
        title="接入指南"
        visible={guideModalVisible}
        onCancel={() => handleGuideModalVisible(false)}
        footer={[
          <Button key="close" onClick={() => handleGuideModalVisible(false)}>
            关闭
          </Button>,
        ]}
        width={600}
      >
        <Card bordered={false}>{guideContent[guidePlatform] || guideContent.wechat}</Card>
      </Modal>
    </PageContainer>
  );
};

export default PayConfigPage;
